package ads.task.service;

import ads.task.db.entity.ExchangeRate;
import ads.task.dto.Rate;
import ads.task.dto.response.NbpApiResponse;
import ads.task.repository.RateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RateService {

    private final RateRepository repository;
    private final NbpApi nbpClient;

    public ExchangeRate getSellRate(String currency, LocalDate date) {

        return repository
                .findByCurrencyCodeAndRateDate(currency, date)
                .orElseGet(() -> {
                    try {
                        return fetchAndSave(currency, date);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    private ExchangeRate fetchAndSave(
            String currency,
            LocalDate date
    ) throws Exception {

        NbpApiResponse response =
                nbpClient.getSellRate(currency, date);

        Rate rate = response.getRates().get(0);
        BigDecimal mid = rate.getAsk().add(rate.getBid()).divide(new BigDecimal(2), RoundingMode.HALF_UP);

        ExchangeRate entity = ExchangeRate.builder()
                .currencyCode(currency)
                .rateDate(date)
                .bid(rate.getBid())
                .ask(rate.getAsk())
                .mid(mid)
                .build();

        return repository.save(entity);
    }
}