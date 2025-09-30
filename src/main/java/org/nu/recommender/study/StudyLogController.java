package org.nu.recommender.study;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.time.Instant;

@RestController
@RequestMapping("/study")
@RequiredArgsConstructor
public class StudyLogController {

    private final StudyEventRepository eventRepository;
    private final ObjectMapper mapper;

    @PostMapping("/log")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResponseEntity<StudyEvent> log(@RequestBody StudyEventDto dto) throws Exception {
        var e = new StudyEvent();
        e.setParticipantId(safe(dto.participantId()));
        e.setSessionId(safe(dto.sessionId()));
        e.setTaskId(safe(dto.taskId()));
        e.setAction(safe(dto.action()));
        e.setTarget(safe(dto.target()));
        e.setStudyVersion(safe(dto.studyVersion()));
        e.setAppVersion(safe(dto.appVersion()));
        e.setTimestamp(dto.timestamp() != null ? dto.timestamp() : java.time.Instant.now());
        e.setMetadataJson(mapper.writeValueAsString(dto.metadata()==null ? java.util.Map.of() : dto.metadata()));
        StudyEvent event = eventRepository.save(e);
        return ResponseEntity.ok(event);
    }

//    @CrossOrigin(origins = "http://localhost:5173")
    @PutMapping("/log/{id}/update")
    public void updateLog(@PathVariable Long id) throws Exception {

        /*var sEvent = eventRepository.findByTaskId(taskId);
        sEvent.ifPresent(e -> {
            e.setTimestamp_end(Instant.now());
            eventRepository.save(e);
        });*/

        /*var e = eventRepository.findByTaskIdOrderByIdDesc(id);
        if (!e.isEmpty()) {
            StudyEvent event = e.get(0);
            event.setTimestamp_end(Instant.now());
            eventRepository.save(event);
        }*/
        var e = eventRepository.findById(id);
            e.ifPresent(event -> {
                event.setTimestamp(Instant.now());
                eventRepository.save(event);
            });
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<StreamingResponseBody> exportCsv(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestParam(required = false) String actions,
            @RequestParam(required = false) String participantId,
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) String taskId
    ) {
        Instant startTs = parseInstant(start);
        Instant endTs   = parseInstant(end);

        java.util.List<String> actionList = null;
        if (actions != null && !actions.isBlank()) {
            actionList = java.util.Arrays.stream(actions.split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).toList();
        }

        var spec = Specification
                .where(StudyEventSpecifications.between(startTs, endTs))
                .and(StudyEventSpecifications.actionIn(actionList))
                .and(StudyEventSpecifications.participantEquals(participantId))
                .and(StudyEventSpecifications.sessionEquals(sessionId))
                .and(StudyEventSpecifications.taskEquals(taskId));

        StreamingResponseBody body = out -> {
            var w = new java.io.BufferedWriter(new java.io.OutputStreamWriter(out));
            w.write("id,participantId,sessionId,taskId,action,target,studyVersion,appVersion,timestamp,metadataJson");
            w.newLine();

            var sort = Sort.by("timestamp").ascending().and(Sort.by("id").ascending());
            for (StudyEvent e : eventRepository.findAll(spec, sort)) {
                w.write(csv(
                        e.getId(), e.getParticipantId(), e.getSessionId(), e.getTaskId(),
                        e.getAction(), e.getTarget(), e.getStudyVersion(), e.getAppVersion(),
                        e.getTimestamp() == null ? "" : e.getTimestamp().toString(),
                        e.getTimestamp_end() == null ? "" : e.getTimestamp_end().toString(),
                        e.getMetadataJson()
                ));
                w.newLine();
            }
            w.flush();
        };

        var headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"study_events.csv\"");
        return new ResponseEntity<>(body, headers, HttpStatus.OK);
    }

    private static String safe(String s){ return (s==null || s.isBlank()) ? null : s; }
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

    /*private String safe(String s){
        return (s==null || s.isBlank()) ? null : s;
    }*/

}
