package demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Handle wallet commands. Spring MVC binds the action and JSON body; Spring commits each request atomically. */
@RestController
@RequestMapping("/api/wallet")
public class WalletController {
    private final Store db;
    public WalletController(Store db) {
        this.db = db;
    }
    @Transactional
    @PostMapping("/{action}/")
    public ResponseEntity<?> handle(@PathVariable String action, @RequestBody ObjectNode b) {
        if (action.equals("schedule")) {
            if (b.get("sender").equals(b.get("receiver")) || b.path("amount").asInt() <= 0
                    || b.path("interval").asInt() <= 0) return status(400);
            db.save("plan", b);
            return status(201);
        }
        if (action.equals("list")) {
            var plans = db.rows("plan").stream().filter(p -> p.get("sender").equals(b.get("sender"))).toList();
            plans.forEach(p -> p.remove("_id"));
            return ok(plans);
        }
        if (action.equals("run")) {
            for (var p : db.rows("plan")) {
                if (p.get("due").asInt() > b.path("day").asInt()
                        || balance(p.get("sender")) < p.get("amount").asInt()) continue;
                db.save("transfer", p.deepCopy().retain("sender", "receiver", "amount"));
                p.put("due", p.get("due").asInt() + p.get("interval").asInt());
                db.update(p);
            }
            return ok(Map.of());
        }
        if (action.equals("ledger")) {
            var transfers = db.rows("transfer");
            transfers.forEach(t -> t.remove("_id"));
            return ok(transfers);
        }
        if (action.equals("balance")) return ok(balance(b.get("user")));
        return status(404);
    }

    private int balance(JsonNode user) {
        int total = 100;
        for (var tx : db.rows("transfer")) {
            if (tx.get("sender").equals(user)) total -= tx.get("amount").asInt();
            if (tx.get("receiver").equals(user)) total += tx.get("amount").asInt();
        }
        return total;
    }

    private ResponseEntity<?> status(int code) {
        return ResponseEntity.status(code).build();
    }

    private ResponseEntity<?> ok(Object body) {
        return ResponseEntity.ok(body);
    }
}
