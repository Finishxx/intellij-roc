empty = {}
record = { a, }
block = { a }
nested = { { a } }
field = { f: { a }, list: [{ a }], arg: Fn({ a }), op: x + { a } }
ext = { ..record, f: { a } }
anno = {
    f: A.B(C, D), E -> F
    f = 1
    f
}
lambda = { f = |x, y| x
    f
}
