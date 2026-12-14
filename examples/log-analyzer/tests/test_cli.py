import io
import json

from log_analyzer.cli import main


def test_text_output(sample_file, capsys):
    assert main([str(sample_file)]) == 0
    out = capsys.readouterr().out
    assert "Requests:    4" in out
    assert "/api/tickets" in out


def test_json_output(sample_file, capsys):
    assert main([str(sample_file), "--json", "--top", "1"]) == 0
    data = json.loads(capsys.readouterr().out)
    assert data["total_requests"] == 4
    assert len(data["top_paths"]) == 1


def test_reads_stdin(monkeypatch, sample_lines, capsys):
    monkeypatch.setattr("sys.stdin", io.StringIO("".join(sample_lines)))
    assert main(["-"]) == 0
    assert "Requests:    4" in capsys.readouterr().out


def test_fails_when_error_rate_exceeds_limit(sample_file, capsys):
    assert main([str(sample_file), "--max-error-rate", "0.1"]) == 1
    assert "exceeds limit" in capsys.readouterr().err


def test_passes_when_error_rate_within_limit(sample_file):
    assert main([str(sample_file), "--max-error-rate", "0.5"]) == 0
