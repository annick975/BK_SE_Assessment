package com.example.bk_mini_wallet.io;

import java.util.Collection;

import org.springframework.stereotype.Component;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.domain.TransferResult;
import com.example.bk_mini_wallet.service.BatchReport;

@Component
public class ReportPrinter {

	// Returns the text instead of printing it, so a test can check it.
	public String format(BatchReport report, Collection<Account> accounts) {
		StringBuilder text = new StringBuilder();
		appendBalances(text, accounts);
		text.append("\n");
		appendTotalFees(text, report);
		text.append("\n");
		appendRejectedTransfers(text, report);
		return text.toString();
	}

	private void appendBalances(StringBuilder text, Collection<Account> accounts) {
		text.append("FINAL BALANCES\n");
		for (Account account : accounts) {
			// Left-aligned number and name, right-aligned balance, so the columns line up.
			text.append(String.format("%-12s%-22s%10d\n",
					account.getAccountNumber(), account.getName(), account.getBalance()));
		}
	}

	private void appendTotalFees(StringBuilder text, BatchReport report) {
		text.append("TOTAL FEES COLLECTED\n");
		text.append(report.totalFees()).append(" RWF\n");
	}

	private void appendRejectedTransfers(StringBuilder text, BatchReport report) {
		text.append("REJECTED TRANSFERS\n");
		int rejectedCount = 0;
		for (TransferResult result : report.results()) {
			if (!result.accepted()) {
				text.append(result.transferId()).append("  ").append(result.reason().getMessage()).append("\n");
				rejectedCount++;
			}
		}
		if (rejectedCount == 0) {
			text.append("None\n");
		}
	}

}
