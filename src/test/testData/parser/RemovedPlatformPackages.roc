platform "ink"
    requires {}
    exposes []
    packages { cli: platform glue, theme: "themes.roc" }
    provides { "draw": draw }

later = 7
