platform "ink"
    requires {}
    exposes []
    packages {}
    provides {}
    targets: {
        files: "objects/",
        exe: { x64mac: ["ink.a", app] },
    }

later = 7
