package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle workflow commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {
    private final Store db;
    public WorkflowController(Store db) {
        this.db = db;
    }
    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        String team = b.path("team").asText("").strip();
        var issues = db.rows("issue").stream().filter(r -> team.equals(r.path("team").asText())).toList();
        if (action.equals("board")) {
            issues.forEach(r -> r.remove("_id"));
            return ok(issues);
        }
        if (action.equals("create")) {
            if (team.isEmpty() || b.path("title").asText("").isEmpty()) return status(400);
            if (b.hasNonNull("parent") && db.rows("issue").stream().noneMatch(r -> r.get("key").equals(b.get("parent"))))
                return status(400);
            String key = team + "-" + (db.rows("issue").size() + 1);
            b.put("team", team).put("key", key);
            db.save("draft", b);
            db.save("audit", b.objectNode().put("key", key));
            return ResponseEntity.status(201).body(b);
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
