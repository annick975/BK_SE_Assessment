package com.example.bk_mini_wallet.repository;

import java.util.List;
import java.util.Optional;

import com.example.bk_mini_wallet.domain.Account;

public interface AccountRepository {

	Optional<Account> findByAccountNumber(String accountNumber);

	void save(Account account);

	List<Account> findAll();

}
