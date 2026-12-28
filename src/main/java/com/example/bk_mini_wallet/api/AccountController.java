package com.example.bk_mini_wallet.api;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

	// The return type is ResponseEntity<Object> because the body is an account on 200 and an error on 404.
	@GetMapping("/accounts/{id}")
	public ResponseEntity<Object> getAccount(@PathVariable("id") String id) {
		Optional<Account> found = accountRepository.findByAccountNumber(id);
		if (found.isEmpty()) {
			ErrorResponse error = new ErrorResponse("Account " + id + " does not exist");
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
		}

		Account account = found.get();
		AccountResponse response = new AccountResponse(
				account.getAccountNumber(), account.getName(), account.getBalance());
		return ResponseEntity.ok(response);
	}

}
