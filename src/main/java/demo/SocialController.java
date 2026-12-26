package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle social commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/social")
public class SocialController {
    private final Store db;
    private final NotificationService notifications;
    public SocialController(Store db, NotificationService notifications) {
        this.db = db;
        this.notifications = notifications;
    }
    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        String actor = b.path("actor").asText();
        String user = b.path("user").asText();
        var links = db.rows("follow").stream()
            .filter(r -> user.equals(r.path("user").asText())).toList();
        var match = links.stream().filter(r -> actor.equals(r.path("actor").asText())).findFirst();
        switch (action) {
            case "follow":
                if (match.isPresent()) return status(400);
                db.save("follow", b);
                return status(201);
            case "unfollow":
                if (match.isEmpty()) return status(404);
                db.remove(match.get());
                return status(204);
            case "publish":
                db.save("release", b);
                notifications.notifyFollowers(actor, b.path("title").asText());
                return status(201);
            case "inbox":
                return ok(db.rows("notice").stream().filter(r -> user.equals(r.path("user").asText()))
                    .map(r -> r.get("title")).toList());
            case "following":
                return ok(links.stream().map(r -> r.get("actor")).toList());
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
