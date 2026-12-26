package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle returns commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/returns")
public class ReturnsController {


    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        if (action.equals("evaluate")) {
            if ("final".equals(b.path("category").asText()))
                return ok(Map.of("decision", "reject", "reason", "category"));
            if (b.path("days").asInt() > 30)
                return ok(Map.of("decision", "reject", "reason", "late"));
            int history = b.path("own").asInt();
            for (var count : b.path("linked")) history += count.asInt();
            int score = history * 10 + (b.path("value").asInt() >= 500 ? 30 : 0);
            String decision = score >= 80 ? "reject" : score >= 40 ? "review" : "approve";
            return ok(Map.of("score", score, "decision", decision, "reason", "risk"));
        }
        return status(404);
    }

    private ResponseEntity<?> status(int code) {
        return ResponseEntity.status(code).build();
    }

    private ResponseEntity<?> ok(Object body) {
        return ResponseEntity.ok(body);
    }
}
