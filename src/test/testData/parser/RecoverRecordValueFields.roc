pun = { first, second third: 3 }
unset = { first: _ second: 2 }
not_unset = { first: _ + f(), second: 2 }
base = { ..r second: 2 }
bad_base = { .._, second: 2 }
constructed = Box.{ first: _ second: 2 }
outside = _
missing = Box.{ bad:
_ = 2
bad_unset = { x: _ + 1 }
later = 3
unclosed = { a: _ + 1
Foo : U8
bar : Str
