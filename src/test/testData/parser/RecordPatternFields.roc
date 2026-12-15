{ left: x right: y third: z } = row
Box.{ left: x right: y } = box
{ first: .., second: x } = row
{ ..tail, first: x second: y } = row
{ first: .. as tail second: x } = row
result = match box { Box.{ key: .. | B another: x } => x }
