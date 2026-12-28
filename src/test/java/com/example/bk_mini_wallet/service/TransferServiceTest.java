package com.example.bk_mini_wallet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.domain.RejectionReason;
import com.example.bk_mini_wallet.domain.Transfer;
import com.example.bk_mini_wallet.domain.TransferResult;
import com.example.bk_mini_wallet.repository.InMemoryAccountRepository;

class TransferServiceTest {

	private static final String ALINE = "1000000001";
	private static final String JEAN = "1000000002";
	private static final String UNKNOWN = "9999999999";

	private InMemoryAccountRepository repository;
	private TransferService transferService;

	@BeforeEach
	void setUp() {
		repository = new InMemoryAccountRepository();
		repository.save(new Account(ALINE, "Aline", 50_000));
		repository.save(new Account(JEAN, "Jean", 20_000));
		transferService = new TransferService(repository, new FeePolicy());
	}

	private long balanceOf(String accountNumber) {
		return repository.findByAccountNumber(accountNumber).get().getBalance();
	}

	@Test
	void unknownSenderIsRejected() {
		TransferResult result = transferService.process(new Transfer("T1", UNKNOWN, JEAN, 1_000));

		assertFalse(result.accepted());
		assertEquals(RejectionReason.ACCOUNT_NOT_FOUND, result.reason());
	}

	@Test
	void unknownReceiverIsRejected() {
		TransferResult result = transferService.process(new Transfer("T1", ALINE, UNKNOWN, 1_000));

		assertFalse(result.accepted());
		assertEquals(RejectionReason.ACCOUNT_NOT_FOUND, result.reason());
	}

	@Test
	void zeroAmountIsRejected() {
		TransferResult result = transferService.process(new Transfer("T1", ALINE, JEAN, 0));

		assertFalse(result.accepted());
		assertEquals(RejectionReason.INVALID_AMOUNT, result.reason());
	}

	@Test
	void negativeAmountIsRejected() {
		TransferResult result = transferService.process(new Transfer("T1", ALINE, JEAN, -2_000));

		assertFalse(result.accepted());
		assertEquals(RejectionReason.INVALID_AMOUNT, result.reason());
	}

	@Test
	void sameSenderAndReceiverIsRejected() {
		TransferResult result = transferService.process(new Transfer("T1", ALINE, ALINE, 1_000));

		assertFalse(result.accepted());
		assertEquals(RejectionReason.SAME_ACCOUNT, result.reason());
	}

	@Test
	void unknownAccountIsReportedBeforeInvalidAmount() {
		TransferResult result = transferService.process(new Transfer("T1", ALINE, UNKNOWN, -2_000));

		assertFalse(result.accepted());
		assertEquals(RejectionReason.ACCOUNT_NOT_FOUND, result.reason());
	}

	@Test
	void freeTransferMovesTheExactAmount() {
		TransferResult result = transferService.process(new Transfer("T1", ALINE, JEAN, 10_000));

		assertTrue(result.accepted());
		assertEquals(0, result.fee());
		assertEquals(40_000, balanceOf(ALINE));
		assertEquals(30_000, balanceOf(JEAN));
	}

	@Test
	void transferAboveTenThousandChargesTheFeeToTheSenderOnly() {
		TransferResult result = transferService.process(new Transfer("T1", ALINE, JEAN, 20_000));

		assertTrue(result.accepted());
		assertEquals(200, result.fee());
		assertEquals(29_800, balanceOf(ALINE));
		assertEquals(40_000, balanceOf(JEAN));
	}

	@Test
	void balanceThatCoversTheAmountButNotTheFeeIsRejected() {
		// Jean has 20,000. Sending 20,000 needs 20,200 with the fee.
		TransferResult result = transferService.process(new Transfer("T1", JEAN, ALINE, 20_000));

		assertFalse(result.accepted());
		assertEquals(RejectionReason.INSUFFICIENT_FUNDS, result.reason());
	}

	@Test
	void balanceOfExactlyAmountPlusFeeIsAccepted() {
		repository.save(new Account("1000000003", "Grace", 20_200));

		TransferResult result = transferService.process(new Transfer("T1", "1000000003", ALINE, 20_000));

		assertTrue(result.accepted());
		assertEquals(200, result.fee());
		assertEquals(0, balanceOf("1000000003"));
		assertEquals(70_000, balanceOf(ALINE));
	}

	@Test
	void rejectedTransferLeavesBothBalancesUnchanged() {
		TransferResult result = transferService.process(new Transfer("T1", JEAN, ALINE, 20_000));

		assertFalse(result.accepted());
		assertEquals(20_000, balanceOf(JEAN));
		assertEquals(50_000, balanceOf(ALINE));
	}

}
