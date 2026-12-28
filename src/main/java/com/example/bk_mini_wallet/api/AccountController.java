package com.example.bk_mini_wallet.api;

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

	@GetMapping("/accounts/{id}")
	public AccountResponse getAccount(@PathVariable("id") String id) {
		Optional<Account> found = accountRepository.findByAccountNumber(id);
		if (found.isEmpty()) {
			// ApiExceptionHandler turns this into a 404 with a JSON error body.
			throw new AccountNotFoundException(id);
		}

		Account account = found.get();
		return new AccountResponse(account.getAccountNumber(), account.getName(), account.getBalance());
	}

}
