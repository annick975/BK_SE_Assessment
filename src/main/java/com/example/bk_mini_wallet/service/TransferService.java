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
	private final FeePolicy feePolicy;

	public TransferService(AccountRepository accountRepository, FeePolicy feePolicy) {
		this.accountRepository = accountRepository;
		this.feePolicy = feePolicy;
	}

	// The checks run in a fixed order and the first one that fails is the reason reported.
	//
	// synchronized: API requests arrive on several threads at once. Without it, two transfers
	// could both read the same balance, both pass the balance check, and one update would
	// overwrite the other. Only one thread at a time may check and change balances.
	public synchronized TransferResult process(Transfer transfer) {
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

		long fee = feePolicy.feeFor(transfer.amount());
		long totalDebit = transfer.amount() + fee;
		if (sender.get().getBalance() < totalDebit) {
			return TransferResult.rejected(transfer.id(), RejectionReason.INSUFFICIENT_FUNDS);
		}

		applyTransfer(sender.get(), receiver.get(), transfer.amount(), totalDebit);
		return TransferResult.accepted(transfer.id(), fee);
	}

	// The fee is taken from the sender only: the receiver gets the plain amount.
	private void applyTransfer(Account sender, Account receiver, long amount, long totalDebit) {
		sender.debit(totalDebit);
		receiver.credit(amount);
		accountRepository.save(sender);
		accountRepository.save(receiver);
	}

}
