#!/bin/bash

# Step 1: Run wrk load test
echo "Starting wrk load test..."
wrk -t10 -c50 -d15s http://localhost:8080/hello

# Step 2: Wait a few seconds to let logs flush
echo "Waiting for log flush..."
sleep 5

# Step 3: Run Python visualization script
echo "Generating dashboard..."
python3 plot_all_metrics.py

echo "Done! Open autothrottle_dashboard.html to view results."
