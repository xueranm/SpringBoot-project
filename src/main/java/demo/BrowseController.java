package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle browse commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/browse")
public class BrowseController {
    private final Fixtures fixtures;
    public BrowseController(Fixtures fixtures) {
        this.fixtures = fixtures;
    }
    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        if (action.equals("find")) {
            var categories = new HashSet<String>();
            visit(b.path("category").asText(), categories);
            String region = b.path("region").asText().strip().toUpperCase(Locale.ROOT);
            int ceiling;
            try {
                ceiling = Integer.parseInt(b.path("maxPrice").asText("99999"));
            } catch (NumberFormatException ex) {
                return status(400);
            }
            List<JsonNode> items = new ArrayList<>();
            for (var p : fixtures.products.get("items")) {
                if (!categories.contains(p.get("category").asText())) continue;
                if (!p.get("regions").findValuesAsText("code").contains(region)) continue;
                if (p.get("price").asInt() <= ceiling) items.add(p);
            }
            items.sort(Comparator.comparingInt((JsonNode p) -> p.get("price").asInt())
                .thenComparingInt(p -> p.get("id").asInt()));
            return ok(items.stream().map(p -> p.get("id")).toList());
        }
        return status(404);
    }

    private void visit(String root, Set<String> found) {
        if (!found.add(root)) return;
        for (var child : fixtures.products.path("tree").path(root)) visit(child.asText(), found);
    }

    private ResponseEntity<?> status(int code) {
        return ResponseEntity.status(code).build();
    }

    private ResponseEntity<?> ok(Object body) {
        return ResponseEntity.ok(body);
    }
}
