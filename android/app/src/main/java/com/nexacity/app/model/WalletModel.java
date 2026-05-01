package com.nexacity.app.model;
import java.util.List;
public class WalletModel {
    public long userId;
    public int balance, totalEarned, totalSpent;
    public List<TransactionModel> transactions;
}