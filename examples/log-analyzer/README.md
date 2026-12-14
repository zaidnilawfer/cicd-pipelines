# log-analyzer

Summarises nginx/Apache **combined** access logs: request count, status
classes, top paths, 5xx paths and error rate. It has no runtime dependencies.
`--max-error-rate` makes it usable as a CI or cron gate.

```bash
pip install -e '.[dev]'
log-analyzer /var/log/nginx/access.log
log-analyzer access.log --json --top 5
zcat access.log.1.gz | log-analyzer - --max-error-rate 0.02   # exit 1 if >2% 5xx
```

Its pipeline uses the reusable
[`reusable-python-ci.yml`](../../.github/workflows/reusable-python-ci.yml).
