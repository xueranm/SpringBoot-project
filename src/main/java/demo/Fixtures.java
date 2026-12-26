package demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.File;
import java.io.IOException;
import org.springframework.stereotype.Component;

/** Load the two read-only catalogs once when Spring constructs this singleton. */
@Component
public class Fixtures {
    final JsonNode movies;
    final JsonNode products;

    public Fixtures(ObjectMapper mapper) throws IOException {
        movies = mapper.readTree(new File("movies.json"));
        products = mapper.readTree(new File("products.json"));
    }
}
