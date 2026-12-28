package com.example.bk_mini_wallet.io;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.domain.Transfer;
import com.example.bk_mini_wallet.repository.AccountRepository;
import com.example.bk_mini_wallet.service.BatchProcessor;
import com.example.bk_mini_wallet.service.BatchReport;

// Spring Boot calls run() once, after the application has started.
@Component
public class BatchRunner implements CommandLineRunner {

	private final CsvAccountLoader accountLoader;
	private final CsvTransferLoader transferLoader;
	private final AccountRepository accountRepository;
	private final BatchProcessor batchProcessor;
	private final ReportPrinter reportPrinter;

	public BatchRunner(CsvAccountLoader accountLoader, CsvTransferLoader transferLoader,
			AccountRepository accountRepository, BatchProcessor batchProcessor, ReportPrinter reportPrinter) {
		this.accountLoader = accountLoader;
		this.transferLoader = transferLoader;
		this.accountRepository = accountRepository;
		this.batchProcessor = batchProcessor;
		this.reportPrinter = reportPrinter;
	}

	@Override
	public void run(String... args) {
		for (Account account : accountLoader.load()) {
			accountRepository.save(account);
		}
		List<Transfer> transfers = transferLoader.load();

		BatchReport report = batchProcessor.process(transfers);

		System.out.println();
		System.out.println(reportPrinter.format(report, accountRepository.findAll()));
	}

}
