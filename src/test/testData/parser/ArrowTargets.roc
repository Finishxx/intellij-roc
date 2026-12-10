methodOnResult = a => f(b).g()
fieldTarget = a -> rec.field(b)(c).after
spacedField = a => rec .field(b)
grouped = a => (|x| x)(b)
qualified = a -> pkg.Mod.f(b)
tagged = a => Mod.Tag(b)
