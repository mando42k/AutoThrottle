import re
import pandas as pd
import plotly.graph_objects as go
from plotly.subplots import make_subplots

# Step 1: Load and parse log data
with open("logger.txt", "r") as file:
    lines = file.readlines()

data = []
pattern = re.compile(
    r"\[AutoThrottle\] ts=(\d+)\s+limit=(\d+)\s+inflight=(\d+)\s+total=(\d+)\s+dropped=(\d+)\s+avgLatencyMs=([\d\.]+)"
)

for line in lines:
    match = pattern.search(line)
    if match:
        ts, limit, inflight, total, dropped, latency = match.groups()
        data.append({
            "timestamp": pd.to_datetime(int(ts), unit='s'),
            "limit": int(limit),
            "inflight": int(inflight),
            "total": int(total),
            "dropped": int(dropped),
            "latency": float(latency)
        })

df = pd.DataFrame(data)

# Step 2: Create subplots
fig = make_subplots(
    rows=3, cols=1,
    subplot_titles=("Connection Limit Over Time", "Average Latency (ms)", "Inflight / Total / Dropped Requests"),
    shared_xaxes=True,
    vertical_spacing=0.08
)

# Plot 1: Connection Limit
fig.add_trace(go.Scatter(x=df["timestamp"], y=df["limit"], name="Limit", line=dict(color="blue")), row=1, col=1)

# Plot 2: Average Latency
fig.add_trace(go.Scatter(x=df["timestamp"], y=df["latency"], name="Avg Latency (ms)", line=dict(color="green")), row=2, col=1)

# Plot 3: Inflight, Total, Dropped
fig.add_trace(go.Scatter(x=df["timestamp"], y=df["inflight"], name="Inflight", line=dict(color="orange")), row=3, col=1)
fig.add_trace(go.Scatter(x=df["timestamp"], y=df["total"], name="Total", line=dict(color="purple")), row=3, col=1)
fig.add_trace(go.Scatter(x=df["timestamp"], y=df["dropped"], name="Dropped", line=dict(color="red")), row=3, col=1)

# Layout updates
fig.update_layout(
    height=900,
    title_text="AutoThrottle Metrics Dashboard",
    showlegend=True
)

# Save to single HTML
fig.write_html("autothrottle_dashboard.html")

