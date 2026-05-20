package ads.task.service;

import ads.task.db.entity.ExchangeRate;
import ads.task.dto.request.CurrencyCostRequest;
import ads.task.dto.Rate;
import ads.task.dto.response.NbpApiResponse;
import ads.task.repository.RateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CostService {

    private final RateRepository repository;
    private final NbpApi nbpClient;

    public BigDecimal calculateTotal(CurrencyCostRequest request) {

        return request.getCurrencies().stream()
                .map(currency -> getRate(currency, request.getDate()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal getRate(String currency, LocalDate date) {

        ExchangeRate rate = repository
                .findByCurrencyCodeAndRateDate(currency.toUpperCase(), date)
                .orElseGet(() -> fetchAndSave(currency, date));

        return rate.getMid();
    }

    private ExchangeRate fetchAndSave(String currency, LocalDate date) {

        NbpApiResponse response = nbpClient.getAverageRate(currency, date);

        Rate rate = response.getRates().get(0);

        ExchangeRate entity = ExchangeRate.builder()
                .currencyCode(currency)
                .rateDate(date)
                .mid(rate.getMid())
                .build();

        return repository.save(entity);
    }
}
