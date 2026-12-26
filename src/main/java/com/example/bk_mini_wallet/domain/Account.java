package com.example.bk_mini_wallet.domain;

public class Account {

	private final String accountNumber;
	private final String name;
	// Whole Rwandan francs.
	private long balance;

	public Account(String accountNumber, String name, long balance) {
		this.accountNumber = accountNumber;
		this.name = name;
		this.balance = balance;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public String getName() {
		return name;
	}

	public long getBalance() {
		return balance;
	}

	// No validation here: the transfer rules are checked by the service before it calls this.
	public void debit(long amount) {
		balance = balance - amount;
	}

	public void credit(long amount) {
		balance = balance + amount;
	}

}
