package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle support commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/support")
public class SupportController {
    private final Store db;
    public SupportController(Store db) {
        this.db = db;
    }
    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        if (action.equals("open")) {
            if (b.path("title").asText("").isBlank()) return status(400);
            int number = db.rows("ticket").size() + 1;
            db.save("draft", b.put("number", number));
            return ResponseEntity.status(201).body(number);
        }
        if (db.rows("ticket").stream().noneMatch(r -> r.get("number").equals(b.get("ticket"))))
            return status(404);
        if (action.equals("reply")) {
            if (b.path("text").asText("").isEmpty()) return status(400);
            db.save("draftReply", b);
            return status(201);
        }
        if (action.equals("thread")) {
            return ok(db.rows("reply").stream().filter(r -> r.get("ticket").equals(b.get("ticket")))
                .map(r -> r.get("text")).toList());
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
