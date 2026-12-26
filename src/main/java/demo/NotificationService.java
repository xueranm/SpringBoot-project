package demo;

import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

/** Deliver in-app notices. Spring injects this service into the publishing controller. */
@Service
public class NotificationService {
    private final Store db;

    public NotificationService(Store db) {
        this.db = db;
    }

    public void notifyFollowers(String actor, String title) {
        for (var link : db.rows("follow")) {
            if (actor.equals(link.path("actor").asText())) {
                db.save("notice", JsonNodeFactory.instance.objectNode()
                    .put("user", link.path("user").asText()).put("title", title));
            }
        }
    }
}
