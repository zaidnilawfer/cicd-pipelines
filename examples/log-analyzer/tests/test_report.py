from log_analyzer.report import build_report


def test_counts_requests_and_skips_invalid_lines(sample_lines):
    report = build_report(sample_lines)
    assert report.total == 4
    assert report.skipped == 1
    assert report.bytes_sent == 512 + 1024 + 128


def test_groups_status_classes_and_paths(sample_lines):
    data = build_report(sample_lines).to_dict()
    assert data["status_classes"] == {"2xx": 2, "4xx": 1, "5xx": 1}
    assert data["top_paths"][0] == ("/api/tickets", 2)
    assert data["top_5xx_paths"] == [("/api/purchase", 1)]


def test_error_rate(sample_lines):
    assert build_report(sample_lines).error_rate == 0.25


def test_empty_input_has_zero_error_rate():
    assert build_report([]).error_rate == 0.0
