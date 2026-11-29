# Task 6: Performance Testing Using Apache JMeter

## Included Files
* `voyara-load-test.jmx` — Apache JMeter 5.6.3 Test Plan comparing **5** vs. **20** concurrent virtual users on `GET http://localhost:8080/app/packages` (Ramp-Up: `5s`, Loop Count: `10`, Summary Report listener attached).
* `jmeter-summary-results.csv` — Side-by-side metrics table (Average Response Time, Throughput, Error Rate).
* `jmeter-performance-comparison.png` — Visual comparison bar chart.

## How to Run
```bash
jmeter -n -t voyara-load-test.jmx -l live-results.jtl -e -o html-report
```
Or open `voyara-load-test.jmx` directly in the Apache JMeter GUI and click **Start**.
