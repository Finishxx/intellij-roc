plain = { first: f second: 2
    third: 3, not_set: _, end: _ }
update = { ..plain, first: f() second: 2 }
built = Box.{ first: _,
    second: { nested: y last: 2 } third: _ }
block = { a
    b }
ambiguous = { x : U8
    x }
unset = { a: _, b: 2 }
built_unset = Box.{ a: 1 b: _ }
tag = Box.{ a: Foo }
comma = Box.{ a: Foo, b: 2 }
no_comma = Box.{ a: Foo b: 2 }
qualified = { a: Foo.Bar }
