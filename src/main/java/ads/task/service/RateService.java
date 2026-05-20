package ads.task.service;

import ads.task.db.entity.ExchangeRate;
import ads.task.dto.Rate;
import ads.task.dto.response.NbpApiResponse;
import ads.task.repository.RateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RateService {

    private final RateRepository repository;
    private final NbpApi nbpClient;

    public ExchangeRate getSellRate(String currency, LocalDate date) {

        return repository
                .findByCurrencyCodeAndRateDate(currency.toUpperCase(), date)
                .map(rate -> {
                    if (hasCompleteRates(rate)) {
                        return rate;
                    }
                    return compliteRates(rate);
                })
                .orElseGet(() -> fetchAndSave(currency, date));
    }

    private boolean hasCompleteRates(ExchangeRate rate) {

        return rate.getBid() != null
                && rate.getAsk() != null
                && rate.getMid() != null;
    }

    private ExchangeRate compliteRates(ExchangeRate existing) {

        ExchangeRate fetched = fetch(
                existing.getCurrencyCode(),
                existing.getRateDate()
        );

        existing.setBid(fetched.getBid());
        existing.setAsk(fetched.getAsk());
        existing.setMid(fetched.getMid());

        return repository.save(existing);

    }

    private ExchangeRate fetch(
            String currency,
            LocalDate date
    ) {

        NbpApiResponse responseSell =
                nbpClient.getSellRate(currency, date);
        Rate rateSell = responseSell.getRates().get(0);

        NbpApiResponse responseAverage =
                nbpClient.getAverageRate(currency, date);
        Rate rateAverage = responseAverage.getRates().get(0);


        return ExchangeRate.builder()
                .currencyCode(currency)
                .rateDate(date)
                .bid(rateSell.getBid())
                .ask(rateSell.getAsk())
                .mid(rateAverage.getMid())
                .build();
    }

    private ExchangeRate fetchAndSave(
            String currency,
            LocalDate date
    ) {
        return repository.save(fetch(currency, date));
    }
}