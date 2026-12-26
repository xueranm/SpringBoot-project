package demo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

/** One order line. Hibernate maps it to H2. Jackson exposes only the public API fields. */
@Entity
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Long id;

    @NotBlank @Size(max = 100)
    public String product;

    @NotNull @Min(0)
    public Integer quantity;

    @NotNull @DecimalMin("0") @Digits(integer = 8, fraction = 2)
    @Column(precision = 10, scale = 2)
    @JsonSerialize(using = ToStringSerializer.class)
    public BigDecimal price;

    @NotNull @Pattern(regexp = "pending|completed")
    public String status = "pending";

    @JsonIgnore
    public Instant createdAt = Instant.now();
}
