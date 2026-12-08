platform "foo"
    requires {} { main! : () => Str }
    exposes [Stdout]
    packages {}
    provides { "main-for-host": main! }