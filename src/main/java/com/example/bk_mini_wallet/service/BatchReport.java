package com.example.bk_mini_wallet.service;

import java.util.List;

import com.example.bk_mini_wallet.domain.TransferResult;

public record BatchReport(List<TransferResult> results, long totalFees) {
}
