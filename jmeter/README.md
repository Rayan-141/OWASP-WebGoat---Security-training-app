# JMeter load scenarios

All three plans send only `GET /WebGoat/login` to the local WebGoat instance. This keeps the workload deterministic and does not create accounts or alter lesson progress.

| Plan | Threads | Ramp-up | Iterations per thread | Purpose |
|---|---:|---:|---:|---|
| `baseline-load-test.jmx` | 5 | 5 seconds | 20 | Low-load baseline |
| `normal-load-test.jmx` | 20 | 20 seconds | 10 | Moderate concurrent traffic |
| `higher-load-test.jmx` | 50 | 30 seconds | 10 | Higher local training load |

These are demonstration profiles, not production capacity targets. Run them only against this local instance or a target whose owner explicitly authorized load testing. Stop if the laptop or WebGoat becomes unresponsive.

## Run from the project root

Install Apache JMeter 5.6.3 or newer, then run one plan at a time:

```sh
jmeter -n -t jmeter/baseline-load-test.jmx -l reports/jmeter/results/baseline.jtl -e -o reports/jmeter/html/baseline
jmeter -n -t jmeter/normal-load-test.jmx -l reports/jmeter/results/normal.jtl -e -o reports/jmeter/html/normal
jmeter -n -t jmeter/higher-load-test.jmx -l reports/jmeter/results/higher.jtl -e -o reports/jmeter/html/higher
```

Create the output folders first. Do not reuse a non-empty HTML output directory; JMeter requires a fresh directory for each report.

After generating the profiles you ran, return to the project root and refresh the readable reports and website copies:

```sh
node tools/postprocess_reports.js
```

The dashboard's timestamps, samples, response metrics and errors come from the newest `.jtl` file generated for that profile. The script applies larger text and spacing to each HTML dashboard and copies the latest report files into `docs/reports/` for the project website. When publishing new results to GitHub Pages, commit and push the generated `reports/` and `docs/reports/` changes.

Review average and percentile response times, throughput, sample count and error percentage together. A single run on one laptop is an observation, not a statistically reliable service-level claim.
