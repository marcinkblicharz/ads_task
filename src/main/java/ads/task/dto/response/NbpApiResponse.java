package ads.task.dto.response;

import ads.task.dto.Rate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NbpApiResponse {

    private String tableType;
    private String currency;
    private String code;
    private List<Rate> rates;
}
