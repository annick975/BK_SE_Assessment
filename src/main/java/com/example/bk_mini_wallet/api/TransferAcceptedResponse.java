package com.example.bk_mini_wallet.api;

public record TransferAcceptedResponse(String transferId, String status, long fee, long fromBalance,
		long toBalance) {
}
