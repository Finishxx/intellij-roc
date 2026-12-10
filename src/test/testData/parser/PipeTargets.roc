methodOnTarget = a |> f(b).g()
methodOnSpacedResult = a |> f(b) .g()
methodOnBrokenResult = a |> f(b)
    .g()
tryResult = a |> f(b)?
tryTarget = a |> r.f(b)?
nextStatement = {
    a |> f
    (b)
}
mixed = !a |> f + b * c |> g
chain = a |> pkg.Mod.f(b) |> g => h -> i
adjacentAccess = a |> f(b).field.0.?next
spacedAccess = a |> f(b) .0 .?next
group = a |> (f + g)(b).h()
listMethod = a |> [1, 2].f(b)
stringMethod = a |> "abc".f(b)?
recordMethod = a |> { key: 1 }.Builder.f()
recordConstruction = a |> f(b).{ key: 1 }.g()
tupleConstruction = a |> (Mod.Tag).(1)
