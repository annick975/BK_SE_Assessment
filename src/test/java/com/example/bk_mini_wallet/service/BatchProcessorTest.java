package com.example.bk_mini_wallet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.domain.RejectionReason;
import com.example.bk_mini_wallet.domain.Transfer;
import com.example.bk_mini_wallet.domain.TransferResult;
import com.example.bk_mini_wallet.io.CsvAccountLoader;
import com.example.bk_mini_wallet.io.CsvTransferLoader;
import com.example.bk_mini_wallet.repository.InMemoryAccountRepository;

// End to end: the real CSV files go through the real loaders, repository and rules.
class BatchProcessorTest {

	private static final long STARTING_TOTAL = 2_225_500;

	private InMemoryAccountRepository repository;
	private BatchReport report;

	@BeforeEach
	void runTheBatch() {
		repository = new InMemoryAccountRepository();
		for (Account account : new CsvAccountLoader().load()) {
			repository.save(account);
		}
		List<Transfer> transfers = new CsvTransferLoader().load();

		TransferService transferService = new TransferService(repository, new FeePolicy());
		BatchProcessor batchProcessor = new BatchProcessor(transferService);
		report = batchProcessor.process(transfers);
	}

	@Test
	void everyTransferHasTheExpectedOutcome() {
		assertEquals(15, report.results().size());

		assertAccepted(0, "T01", 200);
		assertAccepted(1, "T02", 0);
		assertRejected(2, "T03", RejectionReason.INSUFFICIENT_FUNDS);
		assertRejected(3, "T04", RejectionReason.ACCOUNT_NOT_FOUND);
		assertRejected(4, "T05", RejectionReason.SAME_ACCOUNT);
		assertRejected(5, "T06", RejectionReason.INVALID_AMOUNT);
		assertRejected(6, "T07", RejectionReason.INVALID_AMOUNT);
		assertAccepted(7, "T08", 450);
		assertRejected(8, "T09", RejectionReason.INSUFFICIENT_FUNDS);
		assertAccepted(9, "T10", 3_000);
		assertAccepted(10, "T11", 0);
		assertAccepted(11, "T12", 0);
		assertAccepted(12, "T13", 297);
		assertAccepted(13, "T14", 1_200);
		assertRejected(14, "T15", RejectionReason.INSUFFICIENT_FUNDS);
	}

	@Test
	void everyAccountHasTheExpectedFinalBalance() {
		assertEquals(259_500, balanceOf("1000123401"));
		assertEquals(30_000, balanceOf("1000123402"));
		assertEquals(897_000, balanceOf("1000123403"));
		assertEquals(200_000, balanceOf("1000123404"));
		assertEquals(15_000, balanceOf("1000123405"));
		assertEquals(45_003, balanceOf("1000123406"));
		assertEquals(678_800, balanceOf("1000123407"));
		assertEquals(5_000, balanceOf("1000123408"));
		assertEquals(50, balanceOf("1000123409"));
		assertEquals(90_000, balanceOf("1000123410"));
	}

	@Test
	void totalFeesCollectedIs5147() {
		assertEquals(5_147, report.totalFees());
	}

	@Test
	void finalBalancesPlusFeesEqualTheStartingTotal() {
		long sumOfBalances = 0;
		for (Account account : repository.findAll()) {
			sumOfBalances = sumOfBalances + account.getBalance();
		}

		assertEquals(STARTING_TOTAL, sumOfBalances + report.totalFees());
	}

	private void assertAccepted(int index, String transferId, long expectedFee) {
		TransferResult result = report.results().get(index);
		assertEquals(transferId, result.transferId());
		assertTrue(result.accepted(), transferId + " should be accepted");
		assertEquals(expectedFee, result.fee(), "fee of " + transferId);
	}

	private void assertRejected(int index, String transferId, RejectionReason expectedReason) {
		TransferResult result = report.results().get(index);
		assertEquals(transferId, result.transferId());
		assertFalse(result.accepted(), transferId + " should be rejected");
		assertEquals(expectedReason, result.reason(), "reason of " + transferId);
	}

	private long balanceOf(String accountNumber) {
		return repository.findByAccountNumber(accountNumber).get().getBalance();
	}

}
