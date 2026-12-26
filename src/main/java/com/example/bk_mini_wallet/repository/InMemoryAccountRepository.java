package com.example.bk_mini_wallet.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.bk_mini_wallet.domain.Account;

@Repository
public class InMemoryAccountRepository implements AccountRepository {

	// A LinkedHashMap remembers insertion order, so findAll returns accounts in file order.
	private final Map<String, Account> accountsByNumber = new LinkedHashMap<>();

	@Override
	public Optional<Account> findByAccountNumber(String accountNumber) {
		return Optional.ofNullable(accountsByNumber.get(accountNumber));
	}

	@Override
	public void save(Account account) {
		accountsByNumber.put(account.getAccountNumber(), account);
	}

	@Override
	public List<Account> findAll() {
		return new ArrayList<>(accountsByNumber.values());
	}

}
