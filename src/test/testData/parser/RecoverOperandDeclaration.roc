range = 1 ..<
_range = 2
or_value = 1 or
_ = 2
and_value = 1 and # missing operand
Foo := U8
comparison = 1 ==
Opaque :: U8
question = 1 ?
a.Encodable(fmt) : where [a.f : U8]
coalesce = 1 ??
Pair(a, b) = pair
additive = 1 +
N.(a) = tuple
multiplicative = 1 *
N.{ k } = record
before_tuple = 1 +
(p, q) = pair
before_record = 1 +
{ k } = record
before_list = 1 +
[a, b] = values
before_aliased_list = 1 +
[a] as xs = values
before_quote = 1 +
"key" = value
WithDefaults : { a : A ?? 1 +
    b ?: B ?? 1 +
    c? : C ?? 1 +
    _ : D ?? 1 +
    _b : E }
ClosedReject : { a : A ?? 1 +
    Rejected : B, b : C }
after_closed = 1
same_line = 1 + Same : B
branch = match n { A => 1 +
    var item => item }
before_import = 1 +
import Data
before_var = 1 +
var variable = 2
before_expect = 1 +
expect yes
before_while = 1 +
while yes {}
condition = if 1 +
Conditional : U8
iteration = for item in 1 +
Iteration : U8
while 1 +
Loop : U8
lambda = |x| if 1 +
Lambda : U8
subject = match 1 +
Subject : U8
block = { x = 1 +
[a] as xs = values
plain = 1 +
[a, b] = values
y = 1 +
"key" = val
z = 1 +
ann : U8
ann }
call = f(1 +
next = 2
missing_tuple = (1 +
TupleType : U8
missing_list = [1 +
ListType : U8
nested_missing_list = [f(1 +
after_nested = 2
closed_call = f(1 +
other = 2, 3)
closed_record = { a: 1 +
b: 2 }
built = Box.{ a: 1 +
b: 2 }
built_args = Box.(1 +
Next : U8
outer = { x = f(1 +
in_outer = 2
in_outer }
before_record_end = Box.{ a: 1 +
b: 2 +
outside = 3
open_record = { a: 1 +
b: 2
EndOfRecord : U8
OpenType : { a : A ?? 1 +
b : B ?? 1 +
EndOfType : U8
where_method : T where [a.f : U8, { k : U8 ?? 1 +
AfterWhereMethod : U8
guard = match x { p if 1 +
next_guard = 2
block_guard = { first = match x { A if 1 +
next_block_guard = 2
last_guard = match x { A if 1 +
GuardKept : U8
leave_guard = 1 +
GuardExit :
expect 1 == 1
where_owner = { first = 0
x : U8 where [a.f : { k : U8 ?? 1 +
"key" = value
exit_where_owner = 1 +
WhereExit :
expect 1 == 1
open_block = { x = f(1 +
in_block = 2
y = 1 +
Foo :
