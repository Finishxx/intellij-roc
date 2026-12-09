result = match items {
    [1, 2, .. as rest] => rest
    _ => []
}
