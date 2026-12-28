package com.example.bk_mini_wallet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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

	private TransferService transferService;

	@BeforeEach
	void setUp() {
		InMemoryAccountRepository repository = new InMemoryAccountRepository();
		repository.save(new Account(ALINE, "Aline", 50_000));
		repository.save(new Account(JEAN, "Jean", 20_000));
		transferService = new TransferService(repository);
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

}
