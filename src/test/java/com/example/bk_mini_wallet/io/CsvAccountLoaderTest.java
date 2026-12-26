package com.example.bk_mini_wallet.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.bk_mini_wallet.domain.Account;

class CsvAccountLoaderTest {

	private final CsvAccountLoader loader = new CsvAccountLoader();

	@Test
	void loadsAllTenAccounts() {
		List<Account> accounts = loader.load();

		assertEquals(10, accounts.size());
	}

	@Test
	void firstAccountIsAlineUwase() {
		List<Account> accounts = loader.load();

		Account first = accounts.get(0);
		assertEquals("1000123401", first.getAccountNumber());
		assertEquals("Aline Uwase", first.getName());
		assertEquals(250_000, first.getBalance());
	}

	@Test
	void accountEndingIn08StartsWithZeroBalance() {
		List<Account> accounts = loader.load();

		Account eighth = accounts.get(7);
		assertEquals("1000123408", eighth.getAccountNumber());
		assertEquals(0, eighth.getBalance());
	}

}
