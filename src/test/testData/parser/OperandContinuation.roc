name = 1 +
    value
qualified = 1 +
    Mod.name
tag = 1 +
    Tag
call = 1 +
    Pair(a, b)
tuple = 1 +
    (a, b)
record = 1 +
    { a: 2 }
block = 1 +
    { a = 2
      a }
construction = 1 +
    N.(a)
debug = 1 +
    dbg 2
failure = 1 +
    crash "x"
loop = 1 +
    for i in items { i }
effect_loop = 1 +
    for! i in items { i }
ret = 1 +
    return 2
stop = 1 +
    break
with_arrow = match n { A => 1 +
    (p, q) => p }
with_branches = match n { A => 1 + 2
    B => 3 }
