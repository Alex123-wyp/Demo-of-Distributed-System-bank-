package com.eazybytes.gatewayserver.filters;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import reactor.core.publisher.Mono;


/**
 * This filter is responsible to generate a random trace ID or correlation ID into a response
 *
 */
@Configuration
public class ResponseTraceFilter {
    public static final String CORRELATION_ID = "eazybank-correlation-id";
    private static final Logger logger = LoggerFactory.getLogger(ResponseTraceFilter.class);
    @Autowired
    FilterUtility filterUtility;

    @Bean
    public GlobalFilter postGlobalFilter(){
        return (exchange, chain) -> {

            //Mono is from Project Reactor(used by Spring Cloud Gateway and Spring Webflux), think of it like a container for an asynchronous operation that produces 0 or 1 result.
            //Runnable is just () -> {}, run this block of code, it does not return anything
            return chain.filter(exchange).then(Mono.fromRunnable(() -> {
                HttpHeaders requestHeaders = exchange.getRequest().getHeaders();
                String correlationId = filterUtility.getCorrelationId(requestHeaders);
                if(!(exchange.getResponse().getHeaders().toSingleValueMap().containsKey(filterUtility.CORRELATION_ID))){
                    logger.debug("Updated the correlation id to the outbound header: {}", correlationId);
                    //By default, we can not change Rquest Header directly unlessI we use mutate() method, but we can change response header directly
                    exchange.getResponse().getHeaders().add(filterUtility.CORRELATION_ID, correlationId);
                }

            }));
        };
    }
}
