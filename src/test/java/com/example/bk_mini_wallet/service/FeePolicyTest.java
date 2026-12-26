package com.example.bk_mini_wallet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FeePolicyTest {

	private final FeePolicy feePolicy = new FeePolicy();

	@Test
	void exactlyTenThousandIsFree() {
		assertEquals(0, feePolicy.feeFor(10_000));
	}

	@Test
	void oneFrancAboveTheLimitPaysOnePercent() {
		assertEquals(100, feePolicy.feeFor(10_001));
	}

	@Test
	void feeIsRoundedDownToAWholeFranc() {
		assertEquals(101, feePolicy.feeFor(10_199));
	}

	@Test
	void smallAmountIsFree() {
		assertEquals(0, feePolicy.feeFor(1));
	}

	@Test
	void largeAmountPaysOnePercent() {
		assertEquals(3_000, feePolicy.feeFor(300_000));
	}

}
