package com.example.bk_mini_wallet.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.bk_mini_wallet.domain.Transfer;

class CsvTransferLoaderTest {

	private final CsvTransferLoader loader = new CsvTransferLoader();

	@Test
	void loadsAllFifteenTransfers() {
		List<Transfer> transfers = loader.load();

		assertEquals(15, transfers.size());
	}

	@Test
	void transfersAreInFileOrder() {
		List<Transfer> transfers = loader.load();

		for (int i = 0; i < transfers.size(); i++) {
			String expectedId = String.format("T%02d", i + 1);
			assertEquals(expectedId, transfers.get(i).id());
		}
	}

	@Test
	void firstTransferHasAllFourValues() {
		List<Transfer> transfers = loader.load();

		Transfer first = transfers.get(0);
		assertEquals("T01", first.id());
		assertEquals("1000123401", first.fromAccount());
		assertEquals("1000123402", first.toAccount());
		assertEquals(20_000, first.amount());
	}

	@Test
	void negativeAmountIsLoadedAsItIs() {
		List<Transfer> transfers = loader.load();

		Transfer seventh = transfers.get(6);
		assertEquals("T07", seventh.id());
		assertEquals(-2_000, seventh.amount());
	}

}
