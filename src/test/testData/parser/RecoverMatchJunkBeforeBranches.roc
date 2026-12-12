x = match a + @bad stray { _ => 0 }
later = 9

y = match foo bar { _ => 1 }
after = 8

z = match a + @bad(1) { _ => 2 }
last = 7
