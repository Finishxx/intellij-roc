root : Wrap(T, a.Json.Fmt(T), Json.Fmt(a), T(a))
members : [a(T)]
block = {
    expect True
    x : a(T)
    y
}
