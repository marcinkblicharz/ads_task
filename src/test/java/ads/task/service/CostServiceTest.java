package ads.task.service;

import ads.task.db.entity.ExchangeRate;
import ads.task.dto.Rate;
import ads.task.dto.request.CurrencyCostRequest;
import ads.task.dto.response.NbpApiResponse;
import ads.task.repository.RateRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@Slf4j
@ExtendWith(MockitoExtension.class)
class CostServiceTest {

    @Mock
    private RateRepository repository;

    @Mock
    private NbpApi nbpClient;

    @InjectMocks
    private CostService costService;

    private LocalDate date;

    @BeforeEach
    void setUp() {
        date = LocalDate.of(2026, 5, 1);
    }

    @Test
    void localExist() {

        //given
        CurrencyCostRequest request = mock(CurrencyCostRequest.class);

        when(request.getCurrencies()).thenReturn(List.of("USD", "EUR"));
        when(request.getDate()).thenReturn(date);

        ExchangeRate usdRate = ExchangeRate.builder()
                .currencyCode("USD")
                .rateDate(date)
                .mid(BigDecimal.valueOf(4))
                .build();

        ExchangeRate eurRate = ExchangeRate.builder()
                .currencyCode("EUR")
                .rateDate(date)
                .mid(BigDecimal.valueOf(5))
                .build();

        when(repository.findByCurrencyCodeAndRateDate("USD", date))
                .thenReturn(Optional.of(usdRate));

        when(repository.findByCurrencyCodeAndRateDate("EUR", date))
                .thenReturn(Optional.of(eurRate));

        //when
        BigDecimal result = costService.calculateTotal(request);

        //then
        assertEquals(BigDecimal.valueOf(9), result);
        log.warn("CostServiceTest_localExist, result: {}", result);

        verify(repository, times(2)).findByCurrencyCodeAndRateDate(anyString(), eq(date));
        verifyNoInteractions(nbpClient);
    }

    @Test
    void localNotExist() {

        //given
        CurrencyCostRequest request = mock(CurrencyCostRequest.class);

        when(request.getCurrencies()).thenReturn(List.of("USD"));
        when(request.getDate()).thenReturn(date);

        when(repository.findByCurrencyCodeAndRateDate("USD", date))
                .thenReturn(Optional.empty());

        Rate rate = mock(Rate.class);
        when(rate.getMid()).thenReturn(BigDecimal.valueOf(7));

        NbpApiResponse response = mock(NbpApiResponse.class);
        when(response.getRates()).thenReturn(List.of(rate));

        when(nbpClient.getAverageRate("USD", date)).thenReturn(response);

        ExchangeRate savedEntity = ExchangeRate.builder()
                .currencyCode("USD")
                .rateDate(date)
                .mid(BigDecimal.valueOf(7))
                .build();

        when(repository.save(any(ExchangeRate.class))).thenReturn(savedEntity);

        //when
        BigDecimal result = costService.calculateTotal(request);

        //then
        assertEquals(BigDecimal.valueOf(7), result);
        log.warn("CostServiceTest_localNotExist, result: {}", result);

        verify(nbpClient).getAverageRate("USD", date);
        verify(repository).save(any(ExchangeRate.class));
    }
}