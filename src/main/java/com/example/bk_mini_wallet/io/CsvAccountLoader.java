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

import com.example.bk_mini_wallet.domain.Account;

@Component
public class CsvAccountLoader {

	private static final String ACCOUNTS_FILE = "data/accounts.csv";

	public List<Account> load() {
		List<Account> accounts = new ArrayList<>();
		ClassPathResource resource = new ClassPathResource(ACCOUNTS_FILE);
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
			reader.readLine(); // the header row
			String line = reader.readLine();
			while (line != null) {
				if (!line.isBlank()) {
					accounts.add(parseAccount(line));
				}
				line = reader.readLine();
			}
		}
		catch (IOException e) {
			throw new UncheckedIOException("Could not read " + ACCOUNTS_FILE, e);
		}
		return accounts;
	}

	// Columns: account_number,name,balance
	private Account parseAccount(String line) {
		String[] values = line.split(",");
		String accountNumber = values[0].trim();
		String name = values[1].trim();
		long balance = Long.parseLong(values[2].trim());
		return new Account(accountNumber, name, balance);
	}

}
