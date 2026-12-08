platform "foo"
    requires { main! : () => {} }
    exposes [Stdout]
    packages { roc: "0.1.0", pf: "../pf/main.roc" }
    provides { "run": main! }
    targets: {
        inputs_dir: "objects/"
        x64mac: {
            inputs: ["runner.o", app, builtins],
            output: Exe,
            flags: [7, [Debug, named, "quiet", "level-${%}", "${ if flag { n = 1 n } else 2 }"], []],
            strip,
        },
        wasm32: { inputs: [app], output: Wasm },
    }