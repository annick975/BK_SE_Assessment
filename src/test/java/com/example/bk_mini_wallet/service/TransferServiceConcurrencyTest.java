package com.example.bk_mini_wallet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.domain.Transfer;
import com.example.bk_mini_wallet.domain.TransferResult;
import com.example.bk_mini_wallet.repository.InMemoryAccountRepository;

class TransferServiceConcurrencyTest {

	private static final String ALINE = "1000000001";
	private static final String JEAN = "1000000002";
	private static final long STARTING_BALANCE = 5_000_000;
	private static final int THREADS = 16;
	private static final int TRANSFERS = 10_000;

	@Test
	void balancesPlusFeesStillEqualTheStartingTotalAfterParallelTransfers() throws Exception {
		InMemoryAccountRepository repository = new InMemoryAccountRepository();
		repository.save(new Account(ALINE, "Aline", STARTING_BALANCE));
		repository.save(new Account(JEAN, "Jean", STARTING_BALANCE));
		TransferService transferService = new TransferService(repository, new FeePolicy());

		// Half of the transfers go from Aline to Jean and half the other way. Each one pays a fee of 150.
		List<Callable<TransferResult>> tasks = new ArrayList<>();
		for (int i = 0; i < TRANSFERS; i++) {
			String from = (i % 2 == 0) ? ALINE : JEAN;
			String to = (i % 2 == 0) ? JEAN : ALINE;
			Transfer transfer = new Transfer("T" + i, from, to, 15_000);
			tasks.add(() -> transferService.process(transfer));
		}

		ExecutorService executor = Executors.newFixedThreadPool(THREADS);
		// invokeAll runs the tasks on the thread pool and waits until every one has finished.
		List<Future<TransferResult>> futures = executor.invokeAll(tasks);
		executor.shutdown();

		long totalFees = 0;
		for (Future<TransferResult> future : futures) {
			totalFees = totalFees + future.get().fee();
		}
		long alineBalance = repository.findByAccountNumber(ALINE).get().getBalance();
		long jeanBalance = repository.findByAccountNumber(JEAN).get().getBalance();

		assertEquals(TRANSFERS * 150L, totalFees);
		assertEquals(2 * STARTING_BALANCE, alineBalance + jeanBalance + totalFees);
	}

}
