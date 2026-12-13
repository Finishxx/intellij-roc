choose = match input {
    "key=${ name }, label=${_label}; ${_}" => name
    _ => "key=${name + 1}"
}
