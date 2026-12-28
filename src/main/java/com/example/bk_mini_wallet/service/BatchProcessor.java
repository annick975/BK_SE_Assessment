package com.example.bk_mini_wallet.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.example.bk_mini_wallet.domain.Transfer;
import com.example.bk_mini_wallet.domain.TransferResult;

@Component
public class BatchProcessor {

	private final TransferService transferService;

	public BatchProcessor(TransferService transferService) {
		this.transferService = transferService;
	}

	// Transfers run one at a time in list order, so each one sees the balances left by the ones before it.
	public BatchReport process(List<Transfer> transfers) {
		List<TransferResult> results = new ArrayList<>();
		long totalFees = 0;
		for (Transfer transfer : transfers) {
			TransferResult result = transferService.process(transfer);
			results.add(result);
			totalFees = totalFees + result.fee();
		}
		return new BatchReport(results, totalFees);
	}

}
