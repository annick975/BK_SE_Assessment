package com.example.bk_mini_wallet.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.bk_mini_wallet.domain.Transfer;
import com.example.bk_mini_wallet.domain.TransferResult;
import com.example.bk_mini_wallet.repository.AccountRepository;
import com.example.bk_mini_wallet.service.TransferService;

import jakarta.validation.Valid;

@RestController
public class TransferController {

	private final TransferService transferService;
	private final AccountRepository accountRepository;

	public TransferController(TransferService transferService, AccountRepository accountRepository) {
		this.transferService = transferService;
		this.accountRepository = accountRepository;
	}

	@PostMapping("/transfers")
	public ResponseEntity<Object> createTransfer(@Valid @RequestBody TransferRequest request) {
		// The client does not send an id, so one is generated here.
		String transferId = UUID.randomUUID().toString();
		Transfer transfer = new Transfer(transferId, request.fromAccount(), request.toAccount(), request.amount());

		TransferResult result = transferService.process(transfer);

		if (!result.accepted()) {
			TransferRejectedResponse rejected = new TransferRejectedResponse(
					transferId, "REJECTED", result.reason().name(), result.reason().getMessage());
			return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(rejected);
		}

		long fromBalance = balanceOf(transfer.fromAccount());
		long toBalance = balanceOf(transfer.toAccount());
		TransferAcceptedResponse accepted = new TransferAcceptedResponse(
				transferId, "ACCEPTED", result.fee(), fromBalance, toBalance);
		return ResponseEntity.status(HttpStatus.CREATED).body(accepted);
	}

	// Only called after an accepted transfer, so the account is known to exist.
	private long balanceOf(String accountNumber) {
		return accountRepository.findByAccountNumber(accountNumber).get().getBalance();
	}

}
