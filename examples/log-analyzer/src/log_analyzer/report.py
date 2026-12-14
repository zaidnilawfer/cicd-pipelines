"""Aggregate parsed log entries into a summary report."""

from __future__ import annotations

from collections import Counter
from collections.abc import Iterable
from dataclasses import dataclass, field

from log_analyzer.parser import parse_line


@dataclass
class Report:
    total: int = 0
    skipped: int = 0
    bytes_sent: int = 0
    status_classes: Counter[str] = field(default_factory=Counter)
    paths: Counter[str] = field(default_factory=Counter)
    server_errors: Counter[str] = field(default_factory=Counter)

    @property
    def error_rate(self) -> float:
        """Share of requests that returned 5xx, from 0.0 to 1.0."""
        if self.total == 0:
            return 0.0
        return sum(self.server_errors.values()) / self.total

    def to_dict(self, top: int = 10) -> dict:
        return {
            "total_requests": self.total,
            "skipped_lines": self.skipped,
            "bytes_sent": self.bytes_sent,
            "error_rate": round(self.error_rate, 4),
            "status_classes": dict(sorted(self.status_classes.items())),
            "top_paths": self.paths.most_common(top),
            "top_5xx_paths": self.server_errors.most_common(top),
        }


def build_report(lines: Iterable[str]) -> Report:
    report = Report()
    for line in lines:
        if not line.strip():
            continue
        entry = parse_line(line)
        if entry is None:
            report.skipped += 1
            continue
        report.total += 1
        report.bytes_sent += entry.size
        report.status_classes[f"{entry.status // 100}xx"] += 1
        report.paths[entry.path] += 1
        if entry.is_error:
            report.server_errors[entry.path] += 1
    return report
