package com.example.bk_mini_wallet.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.example.bk_mini_wallet.domain.Account;

class InMemoryAccountRepositoryTest {

	private final InMemoryAccountRepository repository = new InMemoryAccountRepository();

	@Test
	void savedAccountCanBeFound() {
		repository.save(new Account("1000000001", "Aline", 5_000));

		Optional<Account> found = repository.findByAccountNumber("1000000001");

		assertTrue(found.isPresent());
		assertEquals("1000000001", found.get().getAccountNumber());
		assertEquals("Aline", found.get().getName());
		assertEquals(5_000, found.get().getBalance());
	}

	@Test
	void unknownAccountNumberReturnsEmpty() {
		repository.save(new Account("1000000001", "Aline", 5_000));

		Optional<Account> found = repository.findByAccountNumber("9999999999");

		assertTrue(found.isEmpty());
	}

	@Test
	void findAllKeepsInsertionOrder() {
		repository.save(new Account("1000000003", "Grace", 300));
		repository.save(new Account("1000000001", "Aline", 100));
		repository.save(new Account("1000000002", "Jean", 200));

		List<Account> accounts = repository.findAll();

		assertEquals(3, accounts.size());
		assertEquals("1000000003", accounts.get(0).getAccountNumber());
		assertEquals("1000000001", accounts.get(1).getAccountNumber());
		assertEquals("1000000002", accounts.get(2).getAccountNumber());
	}

}
