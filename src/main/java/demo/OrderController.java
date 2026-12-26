package demo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Handle the order endpoints. Spring MVC binds paths, query strings and JSON to method arguments. */
@RestController
@RequestMapping("/api/orders/")
public class OrderController {
    private final OrderRepository repo;
    private final ObjectMapper mapper;
    private final Validator validator;

    // Spring injects all three beans through the single constructor.
    public OrderController(OrderRepository repo, ObjectMapper mapper, Validator validator) {
        this.repo = repo;
        this.mapper = mapper;
        this.validator = validator;
    }

    @GetMapping
    public List<Order> list(@RequestParam(required = false) String status) {
        if (status == null) return repo.findAllByOrderByCreatedAtDescIdDesc();
        return repo.findByStatusOrderByCreatedAtDescIdDesc(status);
    }

    @GetMapping("{id}/")
    public Order read(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@Valid @RequestBody Order order) {
        return persist(order);
    }

    @PatchMapping("{id}/")
    public Order patch(@PathVariable Long id, @RequestBody ObjectNode changes) {
        Order order = read(id);
        try {
            // Merge only supplied fields into the existing row, then validate the complete result.
            mapper.readerForUpdating(order).readValue(changes.toString());
        } catch (JsonProcessingException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (!validator.validate(order).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return persist(order);
    }

    private Order persist(Order order) {
        order.price = order.price.setScale(2, RoundingMode.UNNECESSARY);
        return repo.save(order);
    }

    @DeleteMapping("{id}/")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repo.delete(read(id));
    }
}
