plain = { f: |a, b| a f = 1 }
pending = { f: |a, b| "${a}" f = 1 }
cleared = { f: |a, b| "${a->f()}" f = 1 }
later = 2
