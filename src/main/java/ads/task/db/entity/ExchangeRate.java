package ads.task.db.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "exchange_rates",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"currencyCode", "rateDate"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String currencyCode;
    private LocalDate rateDate;
    @Column(precision = 19, scale = 4)
    private BigDecimal bid;
    @Column(precision = 19, scale = 4)
    private BigDecimal ask;
    @Column(precision = 19, scale = 4)
    private BigDecimal mid;

    @PrePersist
    @PreUpdate
    public void toUpper() {
        if (currencyCode != null) {
            currencyCode = currencyCode.toUpperCase();
        }
    }
}