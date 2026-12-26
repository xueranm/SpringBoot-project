package demo;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Keep SQL in one place. Spring injects JdbcTemplate and translates constraint failures. */
@Repository
public class Catalog {
    private final JdbcTemplate db;

    public Catalog(JdbcTemplate db) {
        this.db = db;
    }

    /** One search result. Spring MVC uses Jackson to expose record components as JSON. */
    public record Movie(int id, String title, int year) {}

    public List<Movie> search(String q, int min, int max) {
        return db.query("""
            SELECT id, title, released FROM movie
            WHERE LOCATE(LOWER(?), LOWER(title)) > 0
              AND released >= ? AND released <= ?
            ORDER BY id
            """, (rs, row) -> new Movie(rs.getInt(1), rs.getString(2), rs.getInt(3)),
            q.strip(), min, max);
    }

    public boolean exists(int id) {
        return db.queryForObject("SELECT COUNT(*) FROM movie WHERE id=?", Integer.class, id) > 0;
    }

    public List<Integer> saved() {
        return db.queryForList("SELECT movie_id FROM entry ORDER BY movie_id", Integer.class);
    }

    public void add(int id) {
        db.update("INSERT INTO entry VALUES (?)", id);
    }

    public int remove(int id) {
        return db.update("DELETE FROM entry WHERE movie_id=?", id);
    }
}
