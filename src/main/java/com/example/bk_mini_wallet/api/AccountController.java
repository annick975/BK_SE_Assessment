package com.example.bk_mini_wallet.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.repository.AccountRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

// The @Tag, @Operation, @ApiResponse and @Parameter annotations only describe the endpoints
// for the Swagger page. They do not change how the endpoints behave.
@RestController
@Tag(name = "Accounts", description = "Read account details and balances")
public class AccountController {

	private final AccountRepository accountRepository;

	public AccountController(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	// Accounts come back in the order they were loaded from the file.
	@Operation(summary = "List all accounts", description = "Returns every account in the order of accounts.csv.")
	@ApiResponse(responseCode = "200", description = "All accounts")
	@GetMapping("/accounts")
	public List<AccountResponse> getAllAccounts() {
		List<AccountResponse> responses = new ArrayList<>();
		for (Account account : accountRepository.findAll()) {
			responses.add(toResponse(account));
		}
		return responses;
	}

	@Operation(summary = "Get one account")
	@ApiResponse(responseCode = "200", description = "The account")
	@ApiResponse(responseCode = "404", description = "No account has that number",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	@GetMapping("/accounts/{id}")
	public AccountResponse getAccount(
			@Parameter(description = "The account number", example = "1000123401") @PathVariable("id") String id) {
		Optional<Account> found = accountRepository.findByAccountNumber(id);
		if (found.isEmpty()) {
			// ApiExceptionHandler turns this into a 404 with a JSON error body.
			throw new AccountNotFoundException(id);
		}
		return toResponse(found.get());
	}

	private AccountResponse toResponse(Account account) {
		return new AccountResponse(account.getAccountNumber(), account.getName(), account.getBalance());
	}

}
