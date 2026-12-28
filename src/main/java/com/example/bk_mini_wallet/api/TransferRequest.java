package com.example.bk_mini_wallet.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// amount is Long, not long, so a missing value arrives as null and can be reported.
// There is no "must be positive" rule here on purpose: zero and negative amounts
// go to the service, which rejects them with the business reason.
public record TransferRequest(
		@NotBlank(message = "fromAccount is required") String fromAccount,
		@NotBlank(message = "toAccount is required") String toAccount,
		@NotNull(message = "amount is required") Long amount) {
}
