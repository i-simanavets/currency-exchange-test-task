package com.gravityguild.currencyexchange.client;

import com.gravityguild.currencyexchange.client.dto.ExternalRatesResponse;
import com.gravityguild.currencyexchange.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "mock-provider-1-client",
        url = "${exchange-rate-providers.mock-provider-1.base-url}",
        configuration = FeignConfig.class
)
public interface MockProvider1Client {

    @GetMapping("/api/rates")
    ExternalRatesResponse getRates(@RequestParam("base") String baseCurrency);
}
