"""Command-line entry point: log-analyzer access.log [--json] [--max-error-rate 0.05]."""

from __future__ import annotations

import argparse
import json
import sys
from collections.abc import Sequence

from log_analyzer.report import build_report


def _parse_args(argv: Sequence[str] | None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("logfile", help="access log path, or - for stdin")
    parser.add_argument("--top", type=int, default=10, help="rows in top lists (default 10)")
    parser.add_argument("--json", action="store_true", help="print the report as JSON")
    parser.add_argument(
        "--max-error-rate",
        type=float,
        help="exit 1 if the 5xx rate is above this value (e.g. 0.05), for CI/alerting",
    )
    return parser.parse_args(argv)


def _print_text(data: dict) -> None:
    print(f"Requests:    {data['total_requests']}")
    print(f"Skipped:     {data['skipped_lines']}")
    print(f"Bytes sent:  {data['bytes_sent']}")
    print(f"5xx rate:    {data['error_rate']:.2%}")
    print("Status:      " + ", ".join(f"{k}={v}" for k, v in data["status_classes"].items()))
    print("Top paths:")
    for path, count in data["top_paths"]:
        print(f"  {count:>8}  {path}")


def main(argv: Sequence[str] | None = None) -> int:
    args = _parse_args(argv)
    if args.logfile == "-":
        report = build_report(sys.stdin)
    else:
        with open(args.logfile, encoding="utf-8", errors="replace") as handle:
            report = build_report(handle)

    data = report.to_dict(top=args.top)
    if args.json:
        print(json.dumps(data, indent=2))
    else:
        _print_text(data)

    if args.max_error_rate is not None and report.error_rate > args.max_error_rate:
        print(
            f"5xx rate {report.error_rate:.2%} exceeds limit {args.max_error_rate:.2%}",
            file=sys.stderr,
        )
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
