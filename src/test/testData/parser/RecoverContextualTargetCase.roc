platform "x"
    requires {}
    exposes []
    packages {}
    provides {}
    targets: {
        inputs_Dir: "objects/",
        x64mac: { inpuTs: [app], output: Exe },
    }

later = 7
