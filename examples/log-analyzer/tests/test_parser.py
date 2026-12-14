from log_analyzer.parser import parse_line


def test_parses_combined_format():
    entry = parse_line('1.2.3.4 - - [14/Dec/2026:10:00:00 +0000] "GET /a HTTP/1.1" 200 42 "-" "ua"')
    assert entry is not None
    assert (entry.ip, entry.method, entry.path, entry.status, entry.size) == (
        "1.2.3.4",
        "GET",
        "/a",
        200,
        42,
    )


def test_strips_query_string():
    entry = parse_line('1.2.3.4 - - [t] "GET /search?q=x HTTP/1.1" 200 1 "-" "ua"')
    assert entry is not None
    assert entry.path == "/search"


def test_dash_size_means_zero():
    entry = parse_line('1.2.3.4 - - [t] "GET /a HTTP/1.1" 304 - "-" "ua"')
    assert entry is not None
    assert entry.size == 0


def test_server_errors_are_flagged():
    entry = parse_line('1.2.3.4 - - [t] "GET /a HTTP/1.1" 503 0 "-" "ua"')
    assert entry is not None
    assert entry.is_error


def test_invalid_line_returns_none():
    assert parse_line("not a log line") is None
