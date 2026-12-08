import Dir/
import /Shared/Panel exposing [Panel.Read.*, %, Panel.draw as Draw]
import "labels-${locale}.txt" as labels : Str
import "map.bin" as map : List(U16)
import "notes.txt" as notes : U64
import "settings.bin" as settings : List(U8)
import Shapes exposing [Shapes.Draw.*

later = 7
