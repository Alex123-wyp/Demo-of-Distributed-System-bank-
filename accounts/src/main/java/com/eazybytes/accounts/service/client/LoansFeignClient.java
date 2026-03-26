package com.eazybytes.accounts.service.client;


import com.eazybytes.accounts.dto.CardsDto;
import com.eazybytes.accounts.dto.LoansDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Fallback;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "loans", url="http://loans:8090", fallback = LoansFallback.class)       //My feign client will get connect with eureka server, and get all the instances details with the logical name cards
public interface LoansFeignClient {

    @GetMapping(value = "/api/fetch", consumes = "application/json") //normally consumes specify the request body while produces specify the response body, so in get mapping,
    // we usually do not need to set consumes property
    public ResponseEntity<LoansDto> fetchLoanDetails(@RequestHeader("eazybank-correlation-id") String correlationId, @RequestParam String mobileNumber);

}
