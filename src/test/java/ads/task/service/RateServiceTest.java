package ads.task.service;

import ads.task.db.entity.ExchangeRate;
import ads.task.dto.Rate;
import ads.task.dto.response.NbpApiResponse;
import ads.task.repository.RateRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Slf4j
@ExtendWith(MockitoExtension.class)
class RateServiceTest {

    @Mock
    private RateRepository repository;

    @Mock
    private NbpApi nbpClient;

    @InjectMocks
    private RateService rateService;

    private final LocalDate date = LocalDate.of(2026, 5, 1);

    @Test
    void fromLocal() {

        //given
        ExchangeRate entity = ExchangeRate.builder()
                .currencyCode("USD")
                .rateDate(date)
                .bid(BigDecimal.valueOf(4.30))
                .ask(BigDecimal.valueOf(4.10))
                .mid(BigDecimal.valueOf(4.20))
                .build();

        when(repository.findByCurrencyCodeAndRateDate("USD", date))
                .thenReturn(Optional.of(entity));

        //when
        ExchangeRate result = rateService.getSellRate("USD", date);

        //then
        assertEquals(BigDecimal.valueOf(4.20), result.getMid());
        log.warn("RateServiceTest_fromLocal, CURR: {}, DATE: {}, BID: {}, ASK: {}, MID: {}",
                result.getCurrencyCode(), result.getRateDate(),  result.getBid(), result.getAsk(), result.getMid());
        verifyNoInteractions(nbpClient);
    }

    @Test
    void getFromApi() {

        //given
        when(repository.findByCurrencyCodeAndRateDate("USD", date))
                .thenReturn(Optional.empty());

        Rate rate = mock(Rate.class);
        when(rate.getAsk()).thenReturn(BigDecimal.valueOf(5));
        when(rate.getBid()).thenReturn(BigDecimal.valueOf(3));

        NbpApiResponse response = mock(NbpApiResponse.class);
        when(response.getRates()).thenReturn(List.of(rate));

        Rate averageRate = mock(Rate.class);
        when(averageRate.getMid()).thenReturn(BigDecimal.valueOf(4));

        NbpApiResponse responseAverage = mock(NbpApiResponse.class);
        when(responseAverage.getRates()).thenReturn(List.of(averageRate));

        when(nbpClient.getSellRate("USD", date)).thenReturn(response);
        when(nbpClient.getAverageRate("USD", date)).thenReturn(responseAverage);

        ExchangeRate saved = ExchangeRate.builder()
                .currencyCode("USD")
                .rateDate(date)
                .bid(BigDecimal.valueOf(4.3))
                .ask(BigDecimal.valueOf(4.5))
                .mid(BigDecimal.valueOf(4.4))
                .build();

        when(repository.save(any(ExchangeRate.class))).thenReturn(saved);

        //when
        ExchangeRate result = rateService.getSellRate("USD", date);

        //then
        assertEquals(BigDecimal.valueOf(4.4), result.getMid());
        assertEquals(BigDecimal.valueOf(4.3), result.getBid());
        assertEquals(BigDecimal.valueOf(4.5), result.getAsk());
        log.warn("RateServiceTest_getFromApi, CURR: {}, DATE: {}, BID: {}, ASK: {}, MID: {}",
                result.getCurrencyCode(), result.getRateDate(),  result.getBid(), result.getAsk(), result.getMid());

        verify(nbpClient).getSellRate("USD", date);
        verify(repository).save(any(ExchangeRate.class));
    }

    @Test
    void midCalculation() {

        //given
        when(repository.findByCurrencyCodeAndRateDate("EUR", date))
                .thenReturn(Optional.empty());

        Rate rate = mock(Rate.class);
        when(rate.getAsk()).thenReturn(BigDecimal.valueOf(4.6));
        when(rate.getBid()).thenReturn(BigDecimal.valueOf(4.4));

        NbpApiResponse response = mock(NbpApiResponse.class);
        when(response.getRates()).thenReturn(List.of(rate));

        Rate averageRate = mock(Rate.class);
        when(averageRate.getMid()).thenReturn(BigDecimal.valueOf(4.5));

        NbpApiResponse responseAverage = mock(NbpApiResponse.class);
        when(responseAverage.getRates()).thenReturn(List.of(averageRate));

        when(nbpClient.getSellRate("EUR", date)).thenReturn(response);
        when(nbpClient.getAverageRate("EUR", date)).thenReturn(responseAverage);

        when(repository.save(any(ExchangeRate.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        //when
        ExchangeRate result = rateService.getSellRate("EUR", date);

        //then
        BigDecimal exp = BigDecimal.valueOf(4.5);

        assertEquals(exp, result.getMid());
        log.warn("RateServiceTest_midCalculation, CURR: {}, DATE: {}, MID: {} = EXP: {}",
                result.getCurrencyCode(),  result.getRateDate(), result.getMid(), exp.toString());
    }
}
