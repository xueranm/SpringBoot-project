package demo;

import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

/** Map HTTP requests to catalog operations. Spring MVC binds query strings and path variables. */
@RestController
@RequestMapping("/api")
public class MovieController {
    private final Catalog catalog;

    public MovieController(Catalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/movies/")
    public List<Catalog.Movie> search(@RequestParam(defaultValue = "") String q,
            @RequestParam(name = "min_year", defaultValue = "0") int min,
            @RequestParam(name = "max_year", defaultValue = "9999") int max) {
        if (min < 0 || max > 9999 || min > max) {
            throw new ResponseStatusException(BAD_REQUEST);
        }
        return catalog.search(q, min, max);
    }

    @GetMapping("/watchlist/")
    public List<Integer> saved() {
        return catalog.saved();
    }

    @PostMapping("/watchlist/{id}/")
    public ResponseEntity<Void> add(@PathVariable int id) {
        if (!catalog.exists(id)) return ResponseEntity.notFound().build();
        try {
            catalog.add(id);
            return ResponseEntity.status(CREATED).build();
        } catch (DuplicateKeyException ex) {
            return ResponseEntity.status(CONFLICT).build();
        }
    }

    @DeleteMapping("/watchlist/{id}/")
    public ResponseEntity<Void> remove(@PathVariable int id) {
        if (catalog.remove(id) == 0) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
