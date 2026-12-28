package com.example.bk_mini_wallet.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// amount is Long, not long, so a missing value arrives as null and can be reported.
// There is no "must be positive" rule here on purpose: zero and negative amounts
// go to the service, which rejects them with the business reason.
// The @Schema examples pre-fill the request on the Swagger page.
public record TransferRequest(
		@Schema(example = "1000123401") @NotBlank(message = "fromAccount is required") String fromAccount,
		@Schema(example = "1000123402") @NotBlank(message = "toAccount is required") String toAccount,
		@Schema(example = "20000", description = "Whole Rwandan francs")
		@NotNull(message = "amount is required") Long amount) {
}
