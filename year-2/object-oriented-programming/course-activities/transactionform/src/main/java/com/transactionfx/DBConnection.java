package com.transactionfx;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/aquadel_transaction_db";
    private static final String USER = "root";
    private static final String PASSWORD = "admin123";  

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean insertTransaction(Transaction transaction) {
        String sql = "INSERT INTO tb_transaction (tran_date, last_name, first_name, item, total, tran_status, con_number, del_address, pay_method, item_quantity, item_price, del_fee) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
        try (Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(transaction.getTranDate())); // LocalDate -> sql Date
            ps.setString(2, transaction.getCusLastName());
            ps.setString(3, transaction.getCusFirstName());
            ps.setString(4, transaction.getItem());
            ps.setBigDecimal(5, transaction.getTotAmount());
            ps.setString(6, transaction.getTranStatus());
            ps.setString(7, transaction.getCusConNum());
            ps.setString(8, transaction.getDelAddress());
            ps.setString(9, transaction.getPayMethod());
            ps.setInt(10, transaction.getItemQuantity());
            ps.setBigDecimal(11,transaction.getItemPrice());
            ps.setBigDecimal(12, transaction.getDelFee());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println(">> Failed to save transaction.");
            e.printStackTrace();
            return false;
        }
    }

    public static ArrayList<Transaction> selectTransactions() {
        ArrayList<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM tb_transaction;";
        try (Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaction transaction = new Transaction();
                try {
                    transaction.setTranID(rs.getInt("id"));
                    transaction.setTranDate(rs.getDate("tran_date").toLocalDate());
                    transaction.setCusLastName(rs.getString("last_name"));
                    transaction.setCusFirstName(rs.getString("first_name"));
                    transaction.setItem(rs.getString("item"));
                    transaction.setTotAmount(rs.getBigDecimal("total"));
                    transaction.setTranStatus(rs.getString("tran_status"));
                    transaction.setCusConNum(rs.getString("con_number"));
                    transaction.setDelAddress(rs.getString("del_address"));
                    transaction.setPayMethod(rs.getString("pay_method"));
                    transaction.setItemQuantity(rs.getInt("item_quantity"));
                    transaction.setItemPrice(rs.getBigDecimal("item_price"));
                    transaction.setDelFee(rs.getBigDecimal("del_fee"));
                    transactions.add(transaction);
                } catch (InvalidTransactionException e) {
                    System.out.println(">> Skipped invalid row: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println(">> Failed to retrieve transactions.");
            e.printStackTrace();
            return null;
        }
        return transactions;
    }

    public static boolean updateTransaction(Transaction transaction) {
        String sql = "UPDATE tb_transaction SET tran_date = ?, last_name = ?, first_name = ?, item = ?, total = ?, tran_status = ?, con_number = ?, del_address = ?, pay_method = ?, item_quantity = ?, item_price = ?, del_fee = ? WHERE id = ?;";
        try (Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(transaction.getTranDate())); // LocalDate -> sql Date
            ps.setString(2, transaction.getCusLastName());
            ps.setString(3, transaction.getCusFirstName());
            ps.setString(4, transaction.getItem());
            ps.setBigDecimal(5, transaction.getTotAmount());
            ps.setString(6, transaction.getTranStatus());
            ps.setString(7, transaction.getCusConNum());
            ps.setString(8, transaction.getDelAddress());
            ps.setString(9, transaction.getPayMethod());
            ps.setInt(10, transaction.getItemQuantity());
            ps.setBigDecimal(11, transaction.getItemPrice());
            ps.setBigDecimal(12, transaction.getDelFee());
            ps.setInt(13, transaction.getRecordID());

            return ps.executeUpdate() > 0;
        } catch(SQLException e) {
            System.out.println(">> Failed to update transaction.");
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteTransaction(Transaction transaction) {
        String sql = "DELETE FROM tb_transaction WHERE id = ?;";
        try (Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, transaction.getRecordID());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println(">> Failed to delete transaction.");
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Connected!");
        } catch (SQLException e) {
            System.out.println("An error occurred while connecting to the database.");
            e.printStackTrace();
        }
    }
}