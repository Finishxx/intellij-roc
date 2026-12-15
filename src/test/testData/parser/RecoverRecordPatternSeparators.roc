{ first
    second } = row
{ loose: .. kept: x } = row
{ ..tail kept: x } = row
{ .. kept: x } = row
Box.{ first second: y } = box
alias = |r| {
    { a: .. b } = r
    b
}
after = 1
