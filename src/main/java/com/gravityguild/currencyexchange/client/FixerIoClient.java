package com.gravityguild.currencyexchange.client;

import com.gravityguild.currencyexchange.client.dto.ExternalRatesResponse;
import com.gravityguild.currencyexchange.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "fixer-io-client",
        url = "${exchange-rate-providers.fixer.base-url}",
        configuration = FeignConfig.class
)
public interface FixerIoClient {

    @GetMapping("/latest")
    ExternalRatesResponse getLatestRates(
            @RequestParam("access_key") String apiKey,
            @RequestParam("base") String baseCurrency
    );
}
