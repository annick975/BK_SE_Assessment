package com.example.bk_mini_wallet.api;

public class AccountNotFoundException extends RuntimeException {

	public AccountNotFoundException(String accountNumber) {
		super("Account " + accountNumber + " does not exist");
	}

}
