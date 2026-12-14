zero : () -> T
effect : () => T
empty : ()
one : (()) -> T
nested : A -> (B -> C)
zeroThenArrow : () -> B -> C
returnZero : A -> () -> B
zeroArgInList : A, () -> B, C -> D
application : Dict(k, v -> w)
record : { f : A, B -> C, g : D => E }
group : (A, B -> C)
tuple : (A, () -> B, (C => D))
emptyGroupArgs : (-> T)
trailingGroupArg : (A, B, -> C)
method : A where [a.f : () => B -> C, a.g : A -> (B -> C)]
