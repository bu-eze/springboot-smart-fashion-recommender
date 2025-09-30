package org.nu.recommender.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.nu.recommender.metrics.LatencyEvent;
import org.nu.recommender.metrics.LatencyEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(1)
public class ProductsTimingFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger("Latency");

    @Autowired
    private LatencyEventRepository latencyRepository;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return !(uri.equals("/products") || uri.startsWith("/products/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        long start = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            log.info("Latency[{} {}] {} ms", request.getMethod(), request.getRequestURI(), ms);

            LatencyEvent e = new LatencyEvent();
            e.setMethod(request.getMethod());
            e.setUri(request.getRequestURI());
            e.setQueryString(request.getQueryString());
            e.setStatus(response.getStatus());
            e.setDurationMs(ms);
            e.setTimestamp(java.time.Instant.now());
            latencyRepository.save(e);
        }
    }
}
