package com.example.bk_mini_wallet.domain;

// reason is null when the transfer was accepted.
public record TransferResult(String transferId, boolean accepted, long fee, RejectionReason reason) {

	public static TransferResult accepted(String transferId, long fee) {
		return new TransferResult(transferId, true, fee, null);
	}

	// A rejected transfer charges no fee.
	public static TransferResult rejected(String transferId, RejectionReason reason) {
		return new TransferResult(transferId, false, 0, reason);
	}

}
