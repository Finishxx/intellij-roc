Outer.Box .(first) = source
run = {
    Pack.{ item } = source
    for Nest.{ value } in items { use(value) }
    |A.inner.Box.(..), N.({k: A | B})| item
}
Owner := [Empty].{
    Pack. { payload } = source
    Empty.() = unit
}
result = match source {
    N.{ k: A | B } => 1
    N.() => 2
    { k: A | B } => 3
    _ => 0
}
clean = Box.{ key: N.(a) }
piped = input |> a.Box(T)
