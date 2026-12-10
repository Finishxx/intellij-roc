result = match a {
    A => b => f(),
    B if check(b) => |x| x => f(),
    C if {
        check : A => B
        check = f
        True
    } => b -> f(),
    D if match b {
        _ if check(b) => True
    } => c => f(),
    E => match c {
        _ if check(c) => d => f()
    },
}
