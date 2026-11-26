package com.transactionfx;

import java.math.BigDecimal;
import java.util.ArrayList;

public class TransactionReport {
    public static ArrayList<Transaction> getPendingTransactions(ArrayList<Transaction> transactions) {
        ArrayList<Transaction> pendingTransactions = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (transaction.getTranStatus().equalsIgnoreCase("Pending")) {
                pendingTransactions.add(transaction);
            }
        }
        return pendingTransactions;
    }

    public static ArrayList<Transaction> findByLastName(ArrayList<Transaction> transactions, String lastName) {
        ArrayList<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (lastName.equalsIgnoreCase(t.getCusLastName())) {
                result.add(t);
            }
        }
        return result;
    }

    public static BigDecimal getTotalSales(ArrayList<Transaction> transactions) {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            if (transaction.getTranStatus().equalsIgnoreCase("Settled")) {
                total = total.add(transaction.getTotAmount());
            }
        }
        return total;
    }
}
