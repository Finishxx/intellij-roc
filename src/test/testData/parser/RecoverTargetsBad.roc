platform "foo"
    requires { main! : () => {} }
    exposes [Stdout]
    packages { pf: "../pf/main.roc" }
    provides { "run": main! }
    targets: {
        inputs_dir: "objects/",
        x64mac: {
            inputs: ["runner.o", %, app],
            flags: [Debug, %, [named]],
            %,
            output: Exe,
        },
        %,
        wasm32: { inputs: [app], output: Wasm },
    }

later = 7