package org.nu.recommender.metrics;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.time.Instant;

@RestController
@RequestMapping("/metrics")
@RequiredArgsConstructor
public class MetricsExportController {

    private final LatencyEventRepository repo;

    @GetMapping(value = "/latency.csv", produces = "text/csv")
    public ResponseEntity<StreamingResponseBody> exportLatencyCsv(
            @RequestParam(required = false) String start,   // ISO: 2025-08-24T00:00:00Z
            @RequestParam(required = false) String end,     // ISO
            @RequestParam(required = false) String uriPrefix // e.g. "/products"
    ) {
        Instant startTs = parseInstant(start);
        Instant endTs   = parseInstant(end);

        Specification<LatencyEvent> spec = Specification
                .where(LatencySpecifications.between(startTs, endTs))
                .and(LatencySpecifications.uriStartsWith(uriPrefix));

        StreamingResponseBody body = out -> {
            var w = new java.io.BufferedWriter(new java.io.OutputStreamWriter(out));
            w.write("id,timestamp,method,uri,queryString,status,durationMs");
            w.newLine();

            var sort = Sort.by("timestamp").ascending().and(Sort.by("id").ascending());
            for (LatencyEvent e : repo.findAll(spec, sort)) {
                w.write(csv(
                        e.getId(),
                        e.getTimestamp() == null ? "" : e.getTimestamp().toString(),
                        e.getMethod(),
                        e.getUri(),
                        e.getQueryString(),
                        e.getStatus(),
                        e.getDurationMs()
                ));
                w.newLine();
            }
            w.flush();
        };

        var headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"latency.csv\"");
        return new ResponseEntity<>(body, headers, HttpStatus.OK);
    }

    private static Instant parseInstant(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Instant.parse(s); } catch (Exception e) { return null; }
    }

    private static String csv(Object... cols) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) sb.append(',');
            String v = cols[i] == null ? "" : cols[i].toString();
            v = v.replace("\"", "\"\"");
            sb.append('"').append(v).append('"');
        }
        return sb.toString();
    }

}
