# AutoThrottle Demo (Adaptive)

A small Tomcat demo that applies adaptive concurrency limiting to all requests and exposes a `/hello` endpoint. The limiter uses Netflix's `concurrency-limits` library (Vegas limit) to adjust the allowed in-flight requests based on observed latency.

## What’s Included
- **Tomcat 9 + JDK 17** Docker image that compiles and runs a minimal servlet.
- **Concurrency limiter filter** that logs per-second metrics (limit, inflight, dropped, avg latency).
- **Load test + dashboard**: `wrk` generates load and a Python script builds a Plotly HTML dashboard.

## Requirements
- Docker
- `wrk` (for load testing)
- Python 3.9+ with `pandas` and `plotly`

Install Python deps:
```
python3 -m pip install -r requirements.txt
```

## Quickstart
Build and run the container:
```
docker build -t autothrottle-demo .
docker run --rm -p 8080:8080 autothrottle-demo
```

Open in a browser:
```
http://localhost:8080/hello
```

## Load Test + Metrics Dashboard
The filter prints log lines like:
```
[AutoThrottle] ts=... limit=... inflight=... total=... dropped=... avgLatencyMs=...
```
The plotting script expects those logs in `logger.txt`.

### Step 1: Run container and capture logs
In one terminal:
```
docker run --rm -p 8080:8080 autothrottle-demo | tee logger.txt
```

### Step 2: Run load test and build dashboard
In another terminal:
```
./test_and_plot.sh
```

Open the generated dashboard:
```
open autothrottle_dashboard.html
```

## Configuration
- **Limiter settings**: `webapp/ConcurrencyLimiterFilter.java`
  - `initialLimit` and `maxConcurrency` control Vegas limit behavior.
- **Endpoint behavior**: `webapp/HelloServlet.java`
  - Calls `https://httpbin.org/delay/{0..2}` to simulate upstream latency.

## Notes
- The `/hello` endpoint requires outbound internet access to call `httpbin.org`.
- `logger.txt` and `autothrottle_dashboard.html` are generated locally and are ignored by `.gitignore`.

## License
No license has been specified yet. Add a `LICENSE` file before publishing to GitHub if you want others to reuse this code.
