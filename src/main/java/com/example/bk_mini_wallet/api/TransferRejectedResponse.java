package com.example.bk_mini_wallet.api;

public record TransferRejectedResponse(String transferId, String status, String reason, String message) {
}
