package de.hitohitonika.debt;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "payment_info")
public class PaymentInfo extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true, nullable = false)
    public String name;
    public BigDecimal debt;

    public PaymentInfo(){}

    public PaymentInfo(String name) {
        this.name = name;
        this.debt = new BigDecimal(0);
    }
}
