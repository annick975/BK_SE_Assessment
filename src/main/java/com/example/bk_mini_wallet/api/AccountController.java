package com.example.bk_mini_wallet.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.repository.AccountRepository;

@RestController
public class AccountController {

	private final AccountRepository accountRepository;

	public AccountController(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	// Accounts come back in the order they were loaded from the file.
	@GetMapping("/accounts")
	public List<AccountResponse> getAllAccounts() {
		List<AccountResponse> responses = new ArrayList<>();
		for (Account account : accountRepository.findAll()) {
			responses.add(toResponse(account));
		}
		return responses;
	}

	@GetMapping("/accounts/{id}")
	public AccountResponse getAccount(@PathVariable("id") String id) {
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
