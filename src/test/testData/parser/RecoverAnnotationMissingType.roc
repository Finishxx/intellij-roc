f :
g = 1
h = 2

scope = {
    local :
    g = 1
    h = 2
    h
}

Box := [Box].{
    associated :
    g = 1
    h = 2
}

before_import :
import Foo
kept = 3
