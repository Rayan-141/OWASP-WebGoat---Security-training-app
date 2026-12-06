# JMeter run results

**Target:** local WebGoat 2026.5, `http://127.0.0.1:8090/WebGoat/login`  
**Run date:** 2026-12-06 (local time)  
**JMeter:** 5.6.3  
**Sample:** one HTTP GET to the login page per loop, with a response-code assertion for HTTP 200.

| Profile | Threads | Samples | Errors | Error rate | Average response | Minimum | Maximum | Throughput |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Baseline | 5 | 100 | 0 | 0% | 31.6 ms | 4 ms | 476 ms | 22.8 requests/s |
| Moderate | 20 | 200 | 0 | 0% | 12.4 ms | 4 ms | 121 ms | 10.5 requests/s |
| Higher local load | 50 | 500 | 0 | 0% | 10 ms | 3 ms | 105 ms | 16.9 requests/s |

The values above are the JMeter command-line summaries from one run on this machine. They are not a benchmark or a capacity guarantee. Startup and cache effects, host CPU, Docker scheduling and the short finite request pattern affect results. The baseline's 476 ms maximum is a visible outlier even though its average is 31 ms. Compare repeated runs and percentiles before making performance claims.

Raw `.jtl` samples and HTML dashboards are in `reports/jmeter/results/` and `reports/jmeter/html/`. A failed sandbox attempt was discarded; it had 100% socket-permission errors and is not included in these results.
