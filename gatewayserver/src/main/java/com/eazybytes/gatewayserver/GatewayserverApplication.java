package com.eazybytes.gatewayserver;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreaker;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.reactive.LoadBalancerRetryPolicy;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayserverApplication {
	public static void main(String[] args) {
		SpringApplication.run(GatewayserverApplication.class, args);
	}

//	@Bean
//	public RouteLocator eazyBankRoutConfig(RouteLocatorBuilder routeLocatorBuilder){
//		return routeLocatorBuilder.routes()
//				.route(p -> p
//						.path("/eazybank/accounts/**")
//						.filters(f -> f.rewritePath("/eazybank/accounts/(?<segment>.*)", "/${segment}")
//								.addResponseHeader("X-Response-Time", LocalDateTime.now().toString()))
//						.uri("lb://ACCOUNTS"))
//
//				.route(p -> p
//						.path("/eazybank/loans/**")
//						.filters(f -> f.rewritePath("/eazybank/loans/(?<segment>.*)", "/${segment}")
//								.addResponseHeader("X-Response-Time", LocalDateTime.now().toString()))
//						.uri("lb://LOANS"))
//
//				.route(p -> p
//						.path("/eazybank/cards/**")
//						.filters(f -> f.rewritePath("/eazybank/cards/(?<segment>.*)", "/${segment}")
//								.addResponseHeader("X-Response-Time", LocalDateTime.now().toString()))
//						.uri("lb://CARDS")).build();
//	}

	@Bean
	public RouteLocator eazyBankRoutConfig(RouteLocatorBuilder routeLocatorBuilder){
		return routeLocatorBuilder.routes()
				.route(p -> p
						.path("/eazybank/accounts/**")
						.filters(f -> f.rewritePath("/eazybank/accounts/(?<segment>.*)", "/${segment}")
								.retry(config -> config.setRetries(3)
										.setMethods(HttpMethod.GET)
										.setStatuses(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.BAD_GATEWAY, HttpStatus.SERVICE_UNAVAILABLE, HttpStatus.GATEWAY_TIMEOUT)
										.setBackoff(java.time.Duration.ofMillis(100), java.time.Duration.ofMillis(1000), 2, true))
								.addResponseHeader("X-Response-Time", LocalDateTime.now().toString())
								.circuitBreaker(config -> config.setName("accountsCircuitBreaker")
										.setFallbackUri("forward:/contactSupport")))
						.uri("http://accounts:8080"))
				.route(p -> p
						.path("/eazybank/cards/**")
						.filters(f -> f.rewritePath("/eazybank/cards/(?<segment>.*)", "/${segment}")
								.addResponseHeader("X-Response-Time", LocalDateTime.now().toString())
//										.requestRateLimiter(config -> config.setRateLimiter(redisRateLimiter())
//												.setKeyResolver(userKeyResolver()))
//								.circuitBreaker(config -> config.setName("cardsCircuitBreaker")
//										.setFallbackUri("forward:/contactSupport"))
						)
						.uri("http://cards:9000"))
				.route(p -> p
						.path("/eazybank/loans/**")
						.filters(f -> f.rewritePath("/eazybank/loans/(?<segment>.*)", "/${segment}")
								.addResponseHeader("X-Response-Time", LocalDateTime.now().toString())
//										.requestRateLimiter(config -> config.setRateLimiter(redisRateLimiter())
//												.setKeyResolver(userKeyResolver()))
//								.circuitBreaker(config -> config.setName("loansCircuitBreaker")
//										.setFallbackUri("forward:/contactSupport"))
						)
						.uri("http://loans:8090")).build();
	}

	@Bean
	public Customizer<ReactiveResilience4JCircuitBreakerFactory> defaultCustomizer(){
		return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
				.circuitBreakerConfig(CircuitBreakerConfig.ofDefaults())
				.timeLimiterConfig(TimeLimiterConfig.custom().timeoutDuration(Duration.ofSeconds(10)).build()).build());

	}

//	@Bean
//	public RedisRateLimiter redisRateLimiter(){
//
//		//Each second my user can only make one request
//		return new RedisRateLimiter(1, 1, 1);
//	}
//
//	@Bean
//	KeyResolver userKeyResolver(){
//		return exchange -> Mono.justOrEmpty(exchange.getRequest().getHeaders().getFirst("user"))
//				.defaultIfEmpty("anonymous");
//	}

	//This is not allowed, because java bean only expect method
//	KeyResolver userKeyResolver = (exchange -> Mono.justOrEmpty(exchange.getRequest().getHeaders().getFirst("user"))
//			.defaultIfEmpty("anonymous"));

//	CircuitBreakerConfig circuitBreakerConfig = CircuitBreakerConfig.custom()
//			.failureRateThreshold(50).build();
//	CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.of(circuitBreakerConfig);
//	CircuitBreaker circuitBreakerWithDefaultConfig = circuitBreakerRegistry.circuitBreaker("name1");
//	CircuitBreaker circuitBreakerWithCustomConfig = circuitBreakerRegistry.circuitBreaker("name2", circuitBreakerConfig);
}
