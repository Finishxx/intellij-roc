f : [A ->
g = 1
h = 2

application : Wrap(A =>
(n, m) = row
after_application = 3

tuple : (A, B ->
after_tuple = 4

annotation : A, B ->
after_annotation = 5

method : T where [a.f : A ->
after_method = 6

zero : () =>
after_zero = 7

empty_tuple_function : (->
after_empty_tuple_function = 8

before_import : [A ->
import Foo
after_import = 9

before_method : T where [a.f : A ->
a.g : B -> C]
after_constraint = 10

record : { field: A ->
after_field = 11
last = 12

scope = {
    before = 0
    local : [A ->
    [item] = row
    item
}
