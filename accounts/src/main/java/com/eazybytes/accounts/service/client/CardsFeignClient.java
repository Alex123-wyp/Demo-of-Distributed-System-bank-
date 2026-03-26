package com.eazybytes.accounts.service.client;
import com.eazybytes.accounts.dto.CardsDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "cards", url = "http://cards:9000", fallback = CardsFallback.class)       //My feign client will get connect with eureka server, and get all the instances details with the logical name cards
public interface CardsFeignClient {
    @GetMapping(value = "/api/fetch", consumes = "application/json") //normally consumes specify the request body while produces specify the response body, so in get mapping,
    // we usually do not need to set consumes property
    public ResponseEntity<CardsDto> fetchCardDetails(@RequestHeader("eazybank-correlation-id") String correlationId, @RequestParam String mobileNumber);

}



