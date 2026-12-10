Box := { field : U8 }.{
    make = Box.{ field: 1 }
}
Secret :: U8 .{
    make = Secret.(1)
}

named = Box.{ field }
chained = make(1).{ field: 2 }.field
updated = (box).{ ..base, field: 3 }
tuple = Crate.(1, 2).0
qualified = Store.Crate.(box.{ field })
spaced = Crate .(1)
builder = { field: 1 }.Store.Box.field
empty = {}.Box
