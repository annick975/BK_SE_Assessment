package com.example.bk_mini_wallet.domain;

public enum RejectionReason {

	ACCOUNT_NOT_FOUND("Account does not exist"),
	INVALID_AMOUNT("Amount must be greater than zero"),
	SAME_ACCOUNT("Sender and receiver are the same account"),
	INSUFFICIENT_FUNDS("Sender balance is lower than amount plus fee");

	private final String message;

	RejectionReason(String message) {
		this.message = message;
	}

	public String getMessage() {
		return message;
	}

}
