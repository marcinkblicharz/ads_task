package ads.task.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Rate {

    private String id;
    private LocalDate date;
    private BigDecimal bid;
    private BigDecimal ask;
    private BigDecimal mid;
}