package com.example.bk_mini_wallet.api;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

// Sets the title and description shown at the top of the Swagger page. It has no other behaviour.
@Configuration
@OpenAPIDefinition(info = @Info(
		title = "Mini Wallet API",
		version = "1.0",
		description = "Read account balances and make transfers. Balances start as they stand after the "
				+ "startup batch, are held in memory, and reset when the application restarts."))
public class OpenApiConfig {
}
