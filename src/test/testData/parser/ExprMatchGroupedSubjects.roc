tag = match N({ k: 1 }).g() {
    _ => 0
}
nominal = match N.(a) {
    _ => 1
}
bare = match a
{
    _ => 2
}
