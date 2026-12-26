package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle reviews commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/reviews")
public class ReviewsController {
    private final Store db;
    public ReviewsController(Store db) {
        this.db = db;
    }
    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        if (action.equals("write")) {
            int rating = b.path("rating").asInt();
            var words = Arrays.asList(b.path("text").asText().toLowerCase(Locale.ROOT).split("[^a-z]+"));
            if (words.contains("spam") || rating < 1 || rating > 5) return status(400);
            long count = db.rows("review").stream()
                .filter(r -> r.get("user").equals(b.get("user")))
                .filter(r -> r.get("minute").asInt() > b.path("minute").asInt() - 60).count();
            if (count >= 2) return status(429);
            db.save("review", b);
            return status(201);
        }
        return status(404);
    }

    private ResponseEntity<?> status(int code) {
        return ResponseEntity.status(code).build();
    }

}
