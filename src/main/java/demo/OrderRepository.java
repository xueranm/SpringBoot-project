package demo;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/** Load orders in display order. Spring Data creates the implementation from method names. */
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByOrderByCreatedAtDescIdDesc();
    List<Order> findByStatusOrderByCreatedAtDescIdDesc(String status);
}
