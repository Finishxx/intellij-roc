platform "foo"
    requires {
        main! : () => {}
    }
    exposes [Stdout, Stderr]
    packages {}
    provides { "boot-main": main!, "finish": Worker.Lifecycle.finish! }
    hosted { "notify": Worker.Events.notify!, "count": count }