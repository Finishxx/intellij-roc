values = [return 1, crash "stop", break, for! n in stream n]
value = f(crash "missing", break)
