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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

// The @Tag, @Operation and @ApiResponse annotations only describe the endpoint for the Swagger page.
// The method returns ResponseEntity<Object>, so each response body type is named here for the page.
@RestController
@Tag(name = "Transfers", description = "Move money between two accounts")
public class TransferController {

	private final TransferService transferService;
	private final AccountRepository accountRepository;

	public TransferController(TransferService transferService, AccountRepository accountRepository) {
		this.transferService = transferService;
		this.accountRepository = accountRepository;
	}

	@Operation(summary = "Make a transfer", description = "A fee of 1% is charged to the sender on amounts "
			+ "above 10,000 RWF. Zero and negative amounts are rejected with 422, not 400.")
	@ApiResponse(responseCode = "201", description = "The transfer was accepted",
			content = @Content(schema = @Schema(implementation = TransferAcceptedResponse.class)))
	@ApiResponse(responseCode = "422", description = "A business rule rejected the transfer",
			content = @Content(schema = @Schema(implementation = TransferRejectedResponse.class)))
	@ApiResponse(responseCode = "400", description = "The body is not valid JSON, or a field is missing or blank",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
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
