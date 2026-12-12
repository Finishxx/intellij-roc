calls = match get({ item: 2 }).current.read().?count + extra {
    0 => "empty"
    _ => "some"
}
braces = match { value: 3 } {
    _ => 0
}
