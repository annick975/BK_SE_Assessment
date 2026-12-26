package com.example.bk_mini_wallet.service;

import org.springframework.stereotype.Component;

@Component
public class FeePolicy {

	// Transfers of this amount or less are free.
	private static final long FREE_TRANSFER_LIMIT = 10_000;

	// Dividing by 100 is a fee of 1%.
	private static final long FEE_DIVISOR = 100;

	public long feeFor(long amount) {
		if (amount > FREE_TRANSFER_LIMIT) {
			// Integer division drops the remainder, which rounds the fee down to a whole franc.
			return amount / FEE_DIVISOR;
		}
		return 0;
	}

}
