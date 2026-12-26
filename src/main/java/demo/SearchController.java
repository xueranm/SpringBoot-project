package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle search commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/search")
public class SearchController {
    private final Fixtures fixtures;
    public SearchController(Fixtures fixtures) {
        this.fixtures = fixtures;
    }
    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        if (action.equals("find")) {
            var result = new ArrayList<Integer>();
            String scope = b.path("scope").asText("all");
            String q = b.path("q").asText("").strip().toLowerCase(Locale.ROOT);
            for (JsonNode m : fixtures.movies) {
                if (!m.get("published").asBoolean()) continue;
                var fields = scope.equals("all") ? List.of("title", "celebs") : List.of(scope);
                if (fields.stream().noneMatch(k -> m.path(k).asText().toLowerCase(Locale.ROOT).contains(q))) continue;
                if (List.of("genre", "writer", "director").stream()
                        .anyMatch(k -> b.has(k) && !b.get(k).equals(m.get(k)))) continue;
                int year = m.get("year").asInt();
                double rating = m.get("rating").asDouble();
                if (year < b.path("minYear").asInt(0) || year > b.path("maxYear").asInt(9999)) continue;
                if (rating < b.path("minRating").asDouble(0) || rating > b.path("maxRating").asDouble(10)) continue;
                result.add(m.get("id").asInt());
            }
            return ok(result);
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
