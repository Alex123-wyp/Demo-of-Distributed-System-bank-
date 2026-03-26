package com.eazybytes.gatewayserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.ApplicationContext;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@SpringBootTest(
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {
				"spring.cloud.config.enabled=false",
				"eureka.client.enabled=false"
		}
)
class GatewayserverApplicationTests {

	@Autowired
	private ApplicationContext applicationContext;

	private WebTestClient webTestClient;

	@BeforeEach
	void setUp() {
		webTestClient = WebTestClient.bindToApplicationContext(applicationContext)
				.configureClient()
				.build();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void getRequestsAreAllowedWithoutAuthentication() {
		webTestClient.get()
				.uri("/actuator/health")
				.exchange()
				.expectStatus()
				.value(status -> assertThat(status).isNotEqualTo(401));
	}

	@Test
	void postRequestsToProtectedRoutesRequireAuthentication() {
		webTestClient.post()
				.uri("/eazybank/accounts/test")
				.exchange()
				.expectStatus().isUnauthorized();
	}

	@TestConfiguration
	static class TestConfig {

		@Bean
		ReactiveJwtDecoder jwtDecoder() {
			return token -> Mono.error(new JwtException("JWT decoding is not used in these tests"));
		}
	}

}
