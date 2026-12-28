package com.example.bk_mini_wallet.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.domain.RejectionReason;
import com.example.bk_mini_wallet.domain.TransferResult;
import com.example.bk_mini_wallet.service.BatchReport;

class ReportPrinterTest {

	private final ReportPrinter reportPrinter = new ReportPrinter();

	@Test
	void reportHasBalancesTotalFeesAndRejectedTransfers() {
		List<Account> accounts = List.of(
				new Account("1000000001", "Aline", 29_800),
				new Account("1000000002", "Jean", 40_000));
		List<TransferResult> results = List.of(
				TransferResult.accepted("T1", 200),
				TransferResult.rejected("T2", RejectionReason.INVALID_AMOUNT),
				TransferResult.rejected("T3", RejectionReason.SAME_ACCOUNT));
		BatchReport report = new BatchReport(results, 200);

		String text = reportPrinter.format(report, accounts);

		String expected = "FINAL BALANCES\n"
				+ "1000000001  Aline                      29800\n"
				+ "1000000002  Jean                       40000\n"
				+ "\n"
				+ "TOTAL FEES COLLECTED\n"
				+ "200 RWF\n"
				+ "\n"
				+ "REJECTED TRANSFERS\n"
				+ "T2  Amount must be greater than zero\n"
				+ "T3  Sender and receiver are the same account\n";
		assertEquals(expected, text);
	}

	@Test
	void reportSaysNoneWhenNothingWasRejected() {
		List<Account> accounts = List.of(new Account("1000000001", "Aline", 5_000));
		BatchReport report = new BatchReport(List.of(TransferResult.accepted("T1", 0)), 0);

		String text = reportPrinter.format(report, accounts);

		assertTrue(text.endsWith("REJECTED TRANSFERS\nNone\n"));
	}

}
