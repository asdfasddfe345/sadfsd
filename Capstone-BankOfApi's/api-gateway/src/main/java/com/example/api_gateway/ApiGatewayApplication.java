package com.example.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@EnableDiscoveryClient
@SpringBootApplication
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}
	
	  @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
            // Align paths with service controllers under /api/**
            .route("user-service", r -> r.path("/api/auth/**")
                    .uri("lb://user-service"))
            .route("account-service", r -> r.path("/api/accounts/**")
                    .uri("lb://account-service"))
            .route("transaction-service", r -> r.path("/api/transfers/**")
                    .uri("lb://transaction-service"))
            .build();
    }

}
