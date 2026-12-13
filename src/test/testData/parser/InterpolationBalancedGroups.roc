x = "a ${ ([{ b: "inner }" }], "nested ${2}") } c"
y = """a ${[1]} c
z = match x { "a ${name}" => name _ => 0 }
