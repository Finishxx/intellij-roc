platform "foo"
    requires {
        [Model : model] for main : model -> Str,
        [] for release : Str
    }
    exposes [Simple]
    packages {}
    provides { "init-for-host": init }