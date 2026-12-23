package org.roc.community.roc.formatting

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.util.concurrency.AppExecutorUtil
import org.roc.community.roc.RocMessageBundle
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

internal val ROC_FORMAT_TIMEOUT: Duration = Duration.ofSeconds(10)

internal class RocFormatExitException(val exitCode: Int, message: String, cause: IOException? = null) :
    IOException(message, cause)

@Service
internal class RocFormatTaskFactory(val create: (() -> String) -> FutureTask<String>) {
    constructor() : this({ FutureTask(it) })
}

internal class RocFormatProcess(private val executable: () -> String, input: String, private val timeout: Duration) {
    private val executor = AppExecutorUtil.getAppExecutorService()
    private val worker = service<RocFormatTaskFactory>().create { format(input) }

    fun await(): String {
        executor.execute(worker)
        try {
            return worker.get(timeout.toMillis(), TimeUnit.MILLISECONDS)
        } catch (_: TimeoutException) {
            throw IOException(RocMessageBundle.message("roc.format.timeout"))
        } catch (e: ExecutionException) {
            throw e.cause ?: e
        } finally {
            cancel()
        }
    }

    fun cancel() {
        worker.cancel(true)
    }

    private fun format(input: String): String {
        // Java creates this directory with owner-only permissions on POSIX file systems.
        val directory = Files.createTempDirectory("roc-format-")
        val stdin = directory.resolve("in")
        val stdout = directory.resolve("out")
        val stderr = directory.resolve("err")
        try {
            Files.writeString(stdin, input)
            if (Thread.currentThread().isInterrupted) throw InterruptedException()
            // Regular files allow us to read Roc's output without waiting for its children.
            val process = ProcessBuilder()
                .redirectInput(stdin.toFile())
                .redirectOutput(stdout.toFile())
                .redirectError(stderr.toFile())
                .command(executable(), "fmt", "--stdin")
                .start()
            val exit = try {
                process.waitFor()
            } finally {
                if (process.isAlive) stop(process)
            }
            if (exit != 0) {
                val detail = try {
                    Files.readString(stderr).trim()
                } catch (e: IOException) {
                    throw RocFormatExitException(exit, e.message ?: e.javaClass.simpleName, e)
                }
                throw RocFormatExitException(exit, RocMessageBundle.message("roc.format.exit", exit, detail))
            }
            return Files.readString(stdout).also {
                if (it.isBlank() && input.isNotBlank()) throw IOException(RocMessageBundle.message("roc.format.empty"))
            }
        } finally {
            listOf(stdin, stdout, stderr, directory).forEach(::delete)
        }
    }

    private fun stop(process: Process) {
        val children: List<ProcessHandle>
        try {
            children = process.descendants().use { it.toList() }
            children.forEach { it.destroyForcibly() }
            // Give the parent time to reap the children before killing it.
            if (children.isNotEmpty()) process.waitFor(STOP_WAIT_MS, TimeUnit.MILLISECONDS)
        } finally {
            if (process.isAlive) process.destroyForcibly()
        }
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(STOP_WAIT_MS)
        process.waitFor(STOP_WAIT_MS, TimeUnit.MILLISECONDS)
        while (System.nanoTime() < deadline && children.any { it.isAlive }) Thread.sleep(10)
    }

    private fun delete(path: Path) {
        try {
            Files.deleteIfExists(path)
        } catch (e: IOException) {
            LOG.warn("Could not delete Roc formatter temporary path: $path", e)
        } catch (e: SecurityException) {
            LOG.warn("Could not delete Roc formatter temporary path: $path", e)
        }
    }

    private companion object {
        const val STOP_WAIT_MS = 250L
        val LOG = Logger.getInstance(RocFormatProcess::class.java)
    }
}
