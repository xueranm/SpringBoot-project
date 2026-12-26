package demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import java.io.IOException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** JSON document repository. Spring binds each JDBC operation to the caller's transaction. */
@Repository
public class Store {
    private final JdbcTemplate db;
    private final ObjectMapper mapper;

    public Store(JdbcTemplate db, ObjectMapper mapper) {
        this.db = db;
        this.mapper = mapper;
    }

    public List<ObjectNode> rows(String kind) {
        return db.query("select id,payload from documents where kind=? order by id", (rs, index) -> {
            try {
                ObjectNode row = (ObjectNode) mapper.readTree(rs.getString(2));
                return row.put("_id", rs.getLong(1));
            } catch (IOException ex) {
                throw new IllegalStateException(ex);
            }
        }, kind);
    }

    public void save(String kind, ObjectNode data) {
        db.update("insert into documents(kind,payload) values (?,?)", kind, data.toString());
    }

    public void update(ObjectNode row) {
        db.update("update documents set payload=? where id=?", row.toString(), row.get("_id").asLong());
    }

    public void remove(ObjectNode row) {
        db.update("delete from documents where id=?", row.get("_id").asLong());
    }

    public void clear() {
        db.update("delete from documents");
    }
}
