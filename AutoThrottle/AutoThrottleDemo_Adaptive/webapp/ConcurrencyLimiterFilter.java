import com.netflix.concurrency.limits.Limiter;
import com.netflix.concurrency.limits.limit.VegasLimit;
import com.netflix.concurrency.limits.limiter.DefaultLimiter;
import com.netflix.concurrency.limits.strategy.SimpleStrategy;

import javax.servlet.*;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ConcurrencyLimiterFilter implements Filter {

    private final VegasLimit vegasLimit = VegasLimit.newBuilder()
            .initialLimit(50)
            .maxConcurrency(100)
            .build();

    private final Limiter<Void> limiter = DefaultLimiter.newBuilder()
            .limit(vegasLimit)
            .build(new SimpleStrategy());

    private final AtomicLong lastLogTime = new AtomicLong(System.nanoTime());
    private final AtomicInteger inflight = new AtomicInteger(0);
    private final AtomicInteger dropped = new AtomicInteger(0);
    private final AtomicLong totalLatencyMicros = new AtomicLong(0);
    private final AtomicInteger requestCount = new AtomicInteger(0);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        Optional<Limiter.Listener> optionalListener = limiter.acquire(null);

        if (!optionalListener.isPresent()) {
            ((HttpServletResponse) response).setStatus(429);
            dropped.incrementAndGet();
            System.out.println("[AutoThrottle] 429 Too Many Requests returned at ts=" + System.currentTimeMillis() / 1000);
            return;
        }

        Limiter.Listener listener = optionalListener.get();
        inflight.incrementAndGet();
        long startTime = System.nanoTime();

        try {
            chain.doFilter(request, response);
            long latencyMicros = TimeUnit.NANOSECONDS.toMicros(System.nanoTime() - startTime);
            totalLatencyMicros.addAndGet(latencyMicros);
            requestCount.incrementAndGet();
            listener.onSuccess();
        } catch (Exception e) {
            listener.onIgnore();
            throw e;
        } finally {
            inflight.decrementAndGet();
        }

        long now = System.nanoTime();
        long last = lastLogTime.get();
        if (now - last >= TimeUnit.SECONDS.toNanos(1)) {
            if (lastLogTime.compareAndSet(last, now)) {
                int count = requestCount.getAndSet(0);
                long latencySum = totalLatencyMicros.getAndSet(0);
                int droppedCount = dropped.getAndSet(0);
                double avgLatencyMs = count > 0 ? (latencySum / (double) count) / 1000.0 : 0.0;
                long ts = System.currentTimeMillis() / 1000;
                int limit = vegasLimit.getLimit();
                int inflightNow = inflight.get();

                System.out.printf(
                    "[AutoThrottle] ts=%d limit=%d inflight=%d total=%d dropped=%d avgLatencyMs=%.2f%n",
                    ts, limit, inflightNow, count, droppedCount, avgLatencyMs
                );
            }
        }
    }
}
