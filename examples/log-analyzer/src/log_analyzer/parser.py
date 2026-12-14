"""Parse lines in the nginx/Apache "combined" log format."""

from __future__ import annotations

import re
from dataclasses import dataclass

# 127.0.0.1 - - [10/Oct/2026:13:55:36 +0000] "GET /api/tickets HTTP/1.1" 200 2326 "-" "curl/8.0"
_COMBINED = re.compile(
    r"(?P<ip>\S+) \S+ \S+ \[(?P<time>[^\]]+)\] "
    r'"(?P<method>[A-Z]+) (?P<path>\S+) [^"]*" '
    r"(?P<status>\d{3}) (?P<size>\d+|-)"
)


@dataclass(frozen=True)
class LogEntry:
    ip: str
    time: str
    method: str
    path: str
    status: int
    size: int

    @property
    def is_error(self) -> bool:
        return self.status >= 500


def parse_line(line: str) -> LogEntry | None:
    """Return a LogEntry, or None when the line isn't in combined format."""
    match = _COMBINED.match(line)
    if match is None:
        return None
    size = match["size"]
    return LogEntry(
        ip=match["ip"],
        time=match["time"],
        method=match["method"],
        # Query strings would split one endpoint into many rows in the report.
        path=match["path"].split("?", 1)[0],
        status=int(match["status"]),
        size=0 if size == "-" else int(size),
    )
