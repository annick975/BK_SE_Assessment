package com.example.bk_mini_wallet.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.example.bk_mini_wallet.domain.Transfer;

@Component
public class CsvTransferLoader {

	private static final String TRANSFERS_FILE = "data/transfers.csv";

	public List<Transfer> load() {
		List<Transfer> transfers = new ArrayList<>();
		ClassPathResource resource = new ClassPathResource(TRANSFERS_FILE);
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
			reader.readLine(); // the header row
			String line = reader.readLine();
			while (line != null) {
				if (!line.isBlank()) {
					transfers.add(parseTransfer(line));
				}
				line = reader.readLine();
			}
		}
		catch (IOException e) {
			throw new UncheckedIOException("Could not read " + TRANSFERS_FILE, e);
		}
		return transfers;
	}

	// Columns: id,from_account,to_account,amount
	private Transfer parseTransfer(String line) {
		String[] values = line.split(",");
		String id = values[0].trim();
		String fromAccount = values[1].trim();
		String toAccount = values[2].trim();
		long amount = Long.parseLong(values[3].trim());
		return new Transfer(id, fromAccount, toAccount, amount);
	}

}
