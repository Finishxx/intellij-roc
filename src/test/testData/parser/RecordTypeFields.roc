Options := { wide ?: U8 tight? : U16
    defaulted : Str ?? "seed" _ : U32 _ : U8 ?? 7 _slot : U8 ?? 7 }
Hooks := { make : A, B -> C fallback : () => D ?? choose }
WithDefault : { value : U8 ?? 0, ..row }
WithRow : { value : U8 ..row.F(U16) }
DefaultExpr : { a : A ?? 1 + Foo b : B }
