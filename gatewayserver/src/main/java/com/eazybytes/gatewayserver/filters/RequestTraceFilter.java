package com.eazybytes.gatewayserver.filters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.logging.LoggersEndpoint;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * This filter is responsible to generate a random trace ID or correlation ID whenever a new request come to Spring Gateway server from the external client application
 *
 */

@Order(1)   //use to define the order of execution for your filters
@Component

/**
 * Whenever we want this filter(RequestTraceFilter) to be executed for all kinds of traffic that we are going to be received by your gateway, we need to make sure we
 * implement this global filter
 */
public class RequestTraceFilter implements GlobalFilter {

    private final FilterUtility filterUtility;
    private static final Logger logger = LoggerFactory.getLogger(RequestTraceFilter.class);

    public RequestTraceFilter(FilterUtility filterUtility, LoggersEndpoint loggersEndpoint) {
        this.filterUtility = filterUtility;
    }

    @Override
    /**
     * Mono indicates single object, we do not need to return anything so Mono<Void>
     */
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        HttpHeaders requestHeader = exchange.getRequest().getHeaders();
        if(isCorrelationIdPresent(requestHeader)){
            logger.debug("eazyBank-correlation-id found in RequestTraceFilter: {}",
                    filterUtility.getCorrelationId(requestHeader));
        }else{
            String correlationID = generateCorrelationId();
            exchange = filterUtility.setCorrelationId(exchange, correlationID);
            logger.debug("eazyBank-correlation-id generated in RequestTraceFilter: {}", correlationID);
        }

        return chain.filter(exchange);
    }

    private boolean isCorrelationIdPresent(HttpHeaders requestHeaders){
        if(filterUtility.getCorrelationId(requestHeaders) != null){
            return true;
        }else{
            return false;
        }
    }

    private String generateCorrelationId(){
        return java.util.UUID.randomUUID().toString();
    }


}
