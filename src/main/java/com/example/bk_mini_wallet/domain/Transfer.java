package com.example.bk_mini_wallet.domain;

public record Transfer(String id, String fromAccount, String toAccount, long amount) {
}
