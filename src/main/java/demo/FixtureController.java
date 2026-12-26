package demo;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

/** Reset the local test store. Spring exposes this endpoint only for the disposable lab. */
@RestController
public class FixtureController {
    private final Store db;

    public FixtureController(Store db) {
        this.db = db;
    }

    @PostMapping("/api/fixture/reset/")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        db.clear();
    }
}
