package com.transactionfx;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class TransactionReport {
    public static ArrayList<Transaction> getPendingTransactions(ArrayList<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getTranStatus().equalsIgnoreCase("Pending"))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static ArrayList<Transaction> findByLastName(ArrayList<Transaction> transactions, String lastName) {
        return transactions.stream()
                .filter(t -> lastName.equalsIgnoreCase(t.getCusLastName()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static BigDecimal getTotalSales(ArrayList<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getTranStatus().equalsIgnoreCase("Settled"))
                .map(Transaction::getTotAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}