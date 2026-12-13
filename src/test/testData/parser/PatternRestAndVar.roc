(var left, right) = pair
f = |var arg, .. as _tail| arg
run = {
    for var entry in entries { use(entry) }
    match entries {
        [.. as, x] => x
        [.. as rest] => rest
        [.. as _tail] => 1
        (.. as pair) => pair
        var item => item,
        .. => 0
    }
}
