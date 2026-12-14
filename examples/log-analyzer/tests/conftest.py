import pytest

SAMPLE = """\
10.0.0.1 - - [14/Dec/2026:10:00:00 +0000] "GET /api/tickets?page=2 HTTP/1.1" 200 512 "-" "curl/8.0"
10.0.0.2 - - [14/Dec/2026:10:00:01 +0000] "GET /api/tickets HTTP/1.1" 200 1024 "-" "Mozilla/5.0"
10.0.0.3 - - [14/Dec/2026:10:00:02 +0000] "POST /api/purchase HTTP/1.1" 500 128 "-" "Mozilla/5.0"
10.0.0.4 - - [14/Dec/2026:10:00:03 +0000] "GET /missing HTTP/1.1" 404 - "-" "Mozilla/5.0"
this line is garbage

"""


@pytest.fixture
def sample_lines() -> list[str]:
    return SAMPLE.splitlines(keepends=True)


@pytest.fixture
def sample_file(tmp_path, sample_lines):
    path = tmp_path / "access.log"
    path.write_text("".join(sample_lines))
    return path
