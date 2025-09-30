package org.nu.recommender.metrics;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
public class TimingFilterConfig  {

    private static final Logger log = LoggerFactory.getLogger("Latency");

    @Bean
    public FilterRegistrationBean<Filter> productsTimingFilter() {
        FilterRegistrationBean<Filter> reg = new FilterRegistrationBean<>();
        reg.setFilter(new Filter() {
            @Override
            public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                    throws java.io.IOException, jakarta.servlet.ServletException {
                long start = System.nanoTime();
                chain.doFilter(request, response);
                long ms = (System.nanoTime() - start) / 1_000_000;
                HttpServletRequest req = (HttpServletRequest) request;
                log.info("Latency[{} {}] {} ms", req.getMethod(), req.getRequestURI(), ms);
            }
        });
        // Only these URL patterns will be timed:
        reg.addUrlPatterns("/products", "/products/*");
        reg.setOrder(1);
        return reg;
    }

}
