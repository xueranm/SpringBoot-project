package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle watchlist commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {
    private final Store db;
    public WatchlistController(Store db) {
        this.db = db;
    }
    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        var items = db.rows("saved").stream().filter(r -> r.get("user").equals(b.get("user"))).toList();
        if (action.equals("list")) return ok(items.stream().map(r -> r.get("movie")).toList());
        int movie = b.path("movie").asInt();
        if (movie < 1 || movie > 2) return status(400);
        var match = items.stream().filter(r -> r.get("movie").asInt() == movie).findFirst();
        if (action.equals("add")) {
            if (items.size() > 1) return status(400);
            db.save("saved", b.put("user", "guest"));
            return status(201);
        }
        if (action.equals("remove")) {
            if (match.isEmpty()) return status(404);
            db.rows("saved");
            return status(204);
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
