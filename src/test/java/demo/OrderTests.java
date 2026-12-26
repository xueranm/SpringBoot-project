package demo;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Verify HTTP and database effects. Boot loads the application and MockMvc simulates requests. */
@SpringBootTest
@AutoConfigureMockMvc
class OrderTests {
    @Autowired MockMvc mvc;
    @Autowired OrderRepository repo;
    final String url = "/api/orders/";
    String item;
    Order row;

    @BeforeEach
    void seed() {
        repo.deleteAll();
        row = new Order();
        row.product = "Apple";
        row.quantity = 2;
        row.price = new BigDecimal("2.50");
        row = repo.save(row);
        item = url + row.id + "/";
    }

    @Test void createOrder() throws Exception {
        mvc.perform(post(url).contentType("application/json")
            .content("{\"product\":\"Tea\",\"price\":\"1.00\",\"quantity\":1}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("pending"));
        assertEquals(2, repo.count());
    }

    @Test void filter() throws Exception {
        Order tea = new Order();
        tea.product = "Tea";
        tea.quantity = 1;
        tea.price = BigDecimal.ONE;
        tea.status = "completed";
        repo.save(tea);
        mvc.perform(get(url+"?status=pending")).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].product").value("Apple"));
    }

    @Test void missing() throws Exception {
        mvc.perform(get(url+"999999/")).andExpect(status().isNotFound());
    }

    @Test void partial() throws Exception {
        mvc.perform(patch(item).contentType("application/json").content("{\"quantity\":5}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.product").value("Apple"));
        assertEquals(5, repo.findById(row.id).orElseThrow().quantity.intValue());
    }

    @Test void zero() throws Exception {
        mvc.perform(post(url).contentType("application/json")
            .content("{\"product\":\"Tea\",\"price\":\"1.00\",\"quantity\":0}"))
            .andExpect(status().isBadRequest());
        assertEquals(1, repo.count());
    }

    @Test void deleteOrder() throws Exception {
        mvc.perform(delete(item)).andExpect(status().isNoContent());
        assertFalse(repo.existsById(row.id));
    }

    @Test void read() throws Exception {
        mvc.perform(get(item)).andExpect(jsonPath("$.price").value("2.50"));
    }
}
