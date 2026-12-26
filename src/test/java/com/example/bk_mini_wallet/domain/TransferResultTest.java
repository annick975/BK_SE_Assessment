package com.example.bk_mini_wallet.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TransferResultTest {

	@Test
	void acceptedResultHasFeeAndNoReason() {
		TransferResult result = TransferResult.accepted("T01", 200);

		assertEquals("T01", result.transferId());
		assertTrue(result.accepted());
		assertEquals(200, result.fee());
		assertNull(result.reason());
	}

	@Test
	void rejectedResultHasReasonAndNoFee() {
		TransferResult result = TransferResult.rejected("T03", RejectionReason.INSUFFICIENT_FUNDS);

		assertEquals("T03", result.transferId());
		assertFalse(result.accepted());
		assertEquals(0, result.fee());
		assertEquals(RejectionReason.INSUFFICIENT_FUNDS, result.reason());
	}

	@Test
	void eachReasonHoldsItsMessage() {
		assertEquals("Account does not exist", RejectionReason.ACCOUNT_NOT_FOUND.getMessage());
		assertEquals("Amount must be greater than zero", RejectionReason.INVALID_AMOUNT.getMessage());
		assertEquals("Sender and receiver are the same account", RejectionReason.SAME_ACCOUNT.getMessage());
		assertEquals("Sender balance is lower than amount plus fee",
				RejectionReason.INSUFFICIENT_FUNDS.getMessage());
	}

}
