package com.example.bk_mini_wallet.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.bk_mini_wallet.domain.Account;
import com.example.bk_mini_wallet.domain.RejectionReason;
import com.example.bk_mini_wallet.domain.Transfer;
import com.example.bk_mini_wallet.domain.TransferResult;
import com.example.bk_mini_wallet.repository.AccountRepository;

@Service
public class TransferService {

	private final AccountRepository accountRepository;

	public TransferService(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	// The checks run in a fixed order and the first one that fails is the reason reported.
	public TransferResult process(Transfer transfer) {
		Optional<Account> sender = accountRepository.findByAccountNumber(transfer.fromAccount());
		Optional<Account> receiver = accountRepository.findByAccountNumber(transfer.toAccount());
		if (sender.isEmpty() || receiver.isEmpty()) {
			return TransferResult.rejected(transfer.id(), RejectionReason.ACCOUNT_NOT_FOUND);
		}

		if (transfer.amount() <= 0) {
			return TransferResult.rejected(transfer.id(), RejectionReason.INVALID_AMOUNT);
		}

		if (transfer.fromAccount().equals(transfer.toAccount())) {
			return TransferResult.rejected(transfer.id(), RejectionReason.SAME_ACCOUNT);
		}

		// Not finished: the fee, the balance check and the balance changes are not applied yet.
		return TransferResult.accepted(transfer.id(), 0);
	}

}
