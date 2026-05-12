package ads.task.service;

import ads.task.dto.response.NbpApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class NbpApi {

    private final RestTemplate restTemplate;

    public NbpApiResponse getSellRate(String currency, LocalDate date)  throws Exception {

        String url = String.format(
                "https://api.nbp.pl/api/exchangerates/rates/C/%s/%s/?format=json",
                currency,
                date
        );
        log.debug("url: {}", url);
        return restTemplate.getForObject(url, NbpApiResponse.class);
    }

    public NbpApiResponse getAverageRate(String currency, LocalDate date) {

        String url = String.format(
                "https://api.nbp.pl/api/exchangerates/rates/A/%s/%s/?format=json",
                currency,
                date
        );

        return restTemplate.getForObject(url, NbpApiResponse.class);

    }
}