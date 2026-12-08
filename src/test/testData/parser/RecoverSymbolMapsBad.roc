platform "pulse"
    requires {}
    exposes []
    packages {}
    provides { "start": %, "stop": Methods.stop }
    hosted { %, "connect": Network.Socket.connect! }
    targets: { arm64linux: { inputs: [app], output: Exe } }

later = 7
