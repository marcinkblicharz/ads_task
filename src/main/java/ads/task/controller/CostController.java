package ads.task.controller;

import ads.task.dto.request.CurrencyCostRequest;
import ads.task.dto.response.CurrencyCostResponse;
import ads.task.service.CostService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/cost")
@RequiredArgsConstructor
public class CostController {

    private final CostService service;

    @PostMapping
    public CurrencyCostResponse calculate(@RequestBody CurrencyCostRequest request) {

        BigDecimal total = service.calculateTotal(request);

        return new CurrencyCostResponse(total);
    }
}
