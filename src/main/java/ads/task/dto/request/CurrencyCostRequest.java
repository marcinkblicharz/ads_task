package ads.task.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class CurrencyCostRequest {

    private LocalDate date;
    private List<String> currencies;
}
