package com.transactionfx;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class TransactionAppController {
    @FXML
    private Label lblContactNumber;
    @FXML
    private Label lblDeliveryAddress;
    @FXML
    private Label lblDeliveryFee;
    @FXML
    private Label lblDltMessage;
    @FXML
    private Label lblItemPrice;
    @FXML
    private Label lblItemQuantity;
    @FXML
    private Label lblOperationStatus;
    @FXML
    private Label lblPaymentMethod;
    @FXML
    private Label lblTotalSales;
    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtDltTransactionID;

    // text fields for add record
    @FXML
    private TextField txtItemName;
    @FXML
    private TextField txtItemPrice;
    @FXML
    private TextField txtItemQuantity;
    @FXML
    private TextField txtLastName;
    @FXML
    private TextField txtContactNumber;
    @FXML
    private TextField txtDeliveryAddress;
    @FXML
    private TextField txtDeliveryFee;
    @FXML
    private TextField txtFirstName;

    // text fields for update record
    @FXML
    private TextField txtUpdContactNumber;
    @FXML
    private TextField txtUpdFirstName;
    @FXML
    private TextField txtUpdLastName;
    @FXML
    private TextField txtUpdTransactionID;

    // table and columns
    @FXML
    private TableView<Transaction> tblTransaction;
    @FXML
    private TableColumn<Transaction, Integer> clmID;
    @FXML
    private TableColumn<Transaction, LocalDate> clmDate;
    @FXML
    private TableColumn<Transaction, String> clmFirstName;
    @FXML
    private TableColumn<Transaction, String> clmLastName;
    @FXML
    private TableColumn<Transaction, String> clmItem;
    @FXML
    private TableColumn<Transaction, String> clmStatus;
    @FXML
    private TableColumn<Transaction, BigDecimal> clmTotal;

    // combo boxes
    @FXML
    private ComboBox<String> cbPaymentMethod;
    @FXML
    private ComboBox<String> cbSearch;
    @FXML
    private ComboBox<String> cbTransactionStatus;
    @FXML
    private ComboBox<String> cbUpdStatus;

    // panes
    @FXML
    private VBox addRecordPane;
    @FXML
    private VBox showRecordPane;
    @FXML
    private VBox updateRecordPane;
    @FXML
    private VBox deleteRecordPane;
    @FXML
    private VBox totalSalesPane;

    // state
    private List<VBox> panes;
    private ArrayList<Transaction> transactions;
    private Transaction transactionToUpdate;
    private Transaction transactionToDelete;
    private static final BigDecimal MAX_FEE = new BigDecimal("99.99");
    private static final BigDecimal MAX_TOTAL = new BigDecimal("999999.99");

    @FXML
    private void initialize() {
        panes = List.of(addRecordPane, showRecordPane, updateRecordPane, deleteRecordPane, totalSalesPane);
        showPage(addRecordPane);
        setupComboBoxes();
        setupColumns();
        transactions = new ArrayList<>();
        reloadTransactions();
        setupSelectionListener();
    }

    private void setupComboBoxes() {
        cbPaymentMethod.getItems().addAll("GCash", "Cash");
        cbTransactionStatus.getItems().addAll("Pending", "Settled");
        cbUpdStatus.getItems().addAll("Pending", "Settled");
        cbSearch.getItems().addAll("ID", "Last Name");
        cbPaymentMethod.setValue("GCash");
        cbTransactionStatus.setValue("Pending");
        cbUpdStatus.setValue("Pending");
        cbSearch.setValue("ID");
    }

    private void setupColumns() {
        clmID.setCellValueFactory(new PropertyValueFactory<>("recordID"));
        clmDate.setCellValueFactory(new PropertyValueFactory<>("tranDate"));
        clmLastName.setCellValueFactory(new PropertyValueFactory<>("cusLastName"));
        clmFirstName.setCellValueFactory(new PropertyValueFactory<>("cusFirstName"));
        clmItem.setCellValueFactory(new PropertyValueFactory<>("item"));
        clmStatus.setCellValueFactory(new PropertyValueFactory<>("tranStatus"));
        clmTotal.setCellValueFactory(new PropertyValueFactory<>("totAmount"));
    }

    private void setupSelectionListener() {
        tblTransaction.getSelectionModel().selectedItemProperty().addListener((obs, oldTransaction, newTransaction) -> {
            showTransactionDetails(newTransaction);
        });
    }

    private void showTransactionDetails(Transaction transaction) {
        if (transaction == null) {
            lblContactNumber.setText("-");
            lblDeliveryAddress.setText("-");
            lblPaymentMethod.setText("-");
            lblItemQuantity.setText("-");
            lblItemPrice.setText("-");
            lblDeliveryFee.setText("-");
            return;
        }
        lblContactNumber.setText(transaction.getCusConNum());
        lblDeliveryAddress.setText(transaction.getDelAddress());
        lblPaymentMethod.setText(transaction.getPayMethod());
        lblItemQuantity.setText(String.valueOf(transaction.getItemQuantity()));
        lblItemPrice.setText(transaction.getItemPrice().toString());
        lblDeliveryFee.setText(transaction.getDelFee().toString());
    }

    private void reloadTransactions() {
        ArrayList<Transaction> loaded = DBConnection.selectTransactions();
        if (loaded == null) {
            lblOperationStatus.setText("Could not load records from the database.");
            return;
        }
        transactions = loaded;
    }

    private void showPage(VBox chosen) {
        for (VBox pane : panes) {
            pane.setVisible(false);
            pane.setManaged(false);
        }
        chosen.setVisible(true);
        chosen.setManaged(true);
    }

    private void showTransactions(List<Transaction> toShow) {
        tblTransaction.setItems(FXCollections.observableArrayList(toShow));
    }

    // buttons for switching panes
    @FXML
    void addRecordButtonClicked(ActionEvent event) {
        showPage(addRecordPane);
    }

    @FXML
    void deleteRecordButtonClicked(ActionEvent event) {
        showPage(deleteRecordPane);
    }

    @FXML
    void exitApplicationButtonClicked(ActionEvent event) {
        Platform.exit();
    }

    @FXML
    void updateRecordButtonClicked(ActionEvent event) {
        showPage(updateRecordPane);
    }

    @FXML
    void viewListButtonClicked(ActionEvent event) {
        showPage(showRecordPane);
        showTransactions(transactions);
    }

    @FXML
    void viewPendingsButtonClicked(ActionEvent event) {
        showPage(showRecordPane);
        showTransactions(TransactionReport.getPendingTransactions(transactions));
    }

    @FXML
    void viewRecordButtonClicked(ActionEvent event) {
        showTransactions(new ArrayList<>());
        showPage(showRecordPane);
    }

    @FXML
    void viewTotalSalesButtonClicked(ActionEvent event) {
        showPage(totalSalesPane);
        lblTotalSales.setText("P" + TransactionReport.getTotalSales(transactions).setScale(2, RoundingMode.HALF_UP));
    }

    @FXML
    void saveRecordButtonClicked(ActionEvent event) {
        String cusLastName = txtLastName.getText().trim();
        if (hasError(TransactionValidator.checkString("Last name", cusLastName, 100))) {
            return;
        }
        String cusFirstName = txtFirstName.getText().trim();
        if (hasError(TransactionValidator.checkString("First name", cusFirstName, 100))) {
            return;
        }
        String cusConNum = txtContactNumber.getText().trim();
        if (hasError(TransactionValidator.checkString("Contact number", cusConNum, 11))) {
            return;
        }
        String delAddress = txtDeliveryAddress.getText().trim();
        if (hasError(TransactionValidator.checkString("Delivery address", delAddress, 255))) {
            return;
        }
        String itemName = txtItemName.getText().trim();
        if (hasError(TransactionValidator.checkString("Item name", itemName, 50))) {
            return;
        }
        int quantity;
        String quantityText = txtItemQuantity.getText().trim();
        if (hasError(TransactionValidator.checkWholeNumber("Quantity", quantityText))) {
            return;
        } else {
            quantity = Integer.parseInt(quantityText);
        }
        BigDecimal itemPrice;
        String itemPriceText = txtItemPrice.getText().trim();
        if (hasError(TransactionValidator.checkNumber("Item price", itemPriceText, MAX_TOTAL))) {
            return;
        } else {
            itemPrice = new BigDecimal(itemPriceText);
        }
        BigDecimal delFee;
        String delFeeText = txtDeliveryFee.getText().trim();
        if (hasError(TransactionValidator.checkNumber("Delivery fee", delFeeText, MAX_FEE))) {
            return;
        } else {
            delFee = new BigDecimal(delFeeText);
        }

        // setting the new record using the inputs
        Transaction newTransaction;
        try {
            newTransaction = buildTransaction(cusLastName, cusFirstName, cusConNum, delAddress, itemName, quantity,
                    itemPrice, delFee);
        } catch (InvalidTransactionException e) {
            lblOperationStatus.setText(e.getMessage());
            return;
        }
        if (DBConnection.insertTransaction(newTransaction)) {
            lblOperationStatus.setText("New transaction record saved.");
            reloadTransactions();
            cleanAddForm();
        } else {
            lblOperationStatus.setText("Transaction record failed to save.");
        }
    }

    // clear button for add record pane
    @FXML
    void clearRecordButtonClicked(ActionEvent event) {
        cleanAddForm();
        lblOperationStatus.setText("Inputs cleared.");
    }

    @FXML
    void searchButtonClicked(ActionEvent event) {
        ArrayList<Transaction> foundTransactions = new ArrayList<>();
        if (cbSearch.getValue().equals("ID")) {
            try {
                int tranID = Integer.parseInt(txtSearch.getText().trim());
                Transaction match = findTransactionById(tranID);
                if (match != null) {
                    foundTransactions.add(match);
                }
            } catch (NumberFormatException e) {
                lblOperationStatus.setText("Invalid ID entered.");
                return;
            }
        } else {
            String lastName = txtSearch.getText().trim();
            if (!lastName.isBlank()) {
                foundTransactions = TransactionReport.findByLastName(transactions, lastName);
            } else {
                lblOperationStatus.setText("Invalid last name entered.");
                return;
            }
        }

        showTransactions(foundTransactions);
        if (!foundTransactions.isEmpty()) {
            lblOperationStatus.setText(foundTransactions.size() + " transactions found");
        } else {
            lblOperationStatus.setText("No transactions found");
        }
        txtSearch.clear();
    }

    @FXML
    void updateSearchButtonClicked(ActionEvent event) {
        int tranID;
        try {
            tranID = Integer.parseInt(txtUpdTransactionID.getText().trim());
        } catch (NumberFormatException e) {
            cleanUpdForm();
            lblOperationStatus.setText("Invalid transaction number.");
            return;
        }

        transactionToUpdate = findTransactionById(tranID);
        if (transactionToUpdate == null) {
            cleanUpdForm();
            lblOperationStatus.setText("Transaction not found.");
        } else {
            txtUpdLastName.setText(transactionToUpdate.getCusLastName());
            txtUpdFirstName.setText(transactionToUpdate.getCusFirstName());
            txtUpdContactNumber.setText(transactionToUpdate.getCusConNum());
            cbUpdStatus.setValue(transactionToUpdate.getTranStatus());
        }
    }

    @FXML
    void updateButtonClicked(ActionEvent event) {
        if (transactionToUpdate == null) {
            lblOperationStatus.setText("Search for a transaction first.");
            return;
        }
        String lastName = txtUpdLastName.getText().trim();
        if (hasError(TransactionValidator.checkString("Last name", lastName, 100))) {
            return;
        }
        String firstName = txtUpdFirstName.getText().trim();
        if (hasError(TransactionValidator.checkString("First name", firstName, 100))) {
            return;
        }
        String contactNum = txtUpdContactNumber.getText().trim();
        if (hasError(TransactionValidator.checkString("Contact number", contactNum, 11))) {
            return;
        }
        transactionToUpdate.setCusLastName(lastName);
        transactionToUpdate.setCusFirstName(firstName);
        transactionToUpdate.setCusConNum(contactNum);
        transactionToUpdate.setTranStatus(cbUpdStatus.getValue());

        if (DBConnection.updateTransaction(transactionToUpdate)) {
            lblOperationStatus.setText("Transaction updated successfully.");
        } else {
            lblOperationStatus.setText("Transaction update failed.");
        }
        reloadTransactions();
        cleanUpdForm();
    }

    // clear button for update record pane
    @FXML
    void clearButtonClicked(ActionEvent event) {
        cleanUpdForm();
        lblOperationStatus.setText("Inputs cleared.");
    }

    @FXML
    void searchDltButtonClicked(ActionEvent event) {
        int tranID;
        try {
            tranID = Integer.parseInt(txtDltTransactionID.getText().trim());
        } catch (NumberFormatException e) {
            lblOperationStatus.setText("Invalid transaction number.");
            cleanDltForm();
            return;
        }

        transactionToDelete = findTransactionById(tranID);
        if (transactionToDelete == null) {
            cleanDltForm();
            lblOperationStatus.setText("Transaction not found.");
        } else {
            lblDltMessage.setText("Transaction # " + transactionToDelete.getRecordID() + ": "
                    + transactionToDelete.getCusFirstName() + " " + transactionToDelete.getCusLastName() + " ("
                    + transactionToDelete.getTranDate() + ")");
        }
    }

    @FXML
    void deleteButtonClicked(ActionEvent event) {
        if (transactionToDelete == null) {
            lblOperationStatus.setText("Search for a transaction first.");
            return;
        }
        if (DBConnection.deleteTransaction(transactionToDelete)) {
            lblOperationStatus.setText("Transaction deleted successfully.");
            reloadTransactions();
        } else {
            lblOperationStatus.setText("Transaction deletion failed.");
        }
        cleanDltForm();
    }

    private Transaction findTransactionById(int id) {
        for (Transaction t : transactions) {
            if (id == t.getRecordID()) {
                return t;
            }
        }
        return null;
    }

    private Transaction buildTransaction(String cusLastName, String cusFirstName, String cusConNum, String delAddress,
            String itemName, int quantity, BigDecimal itemPrice, BigDecimal delFee) throws InvalidTransactionException {
        Transaction transaction = new Transaction();
        transaction.setTranDate(LocalDate.now());
        transaction.setCusLastName(cusLastName);
        transaction.setCusFirstName(cusFirstName);
        transaction.setCusConNum(cusConNum);
        transaction.setDelAddress(delAddress);
        transaction.setItem(itemName);
        transaction.setTranStatus(cbTransactionStatus.getValue());
        transaction.setPayMethod(cbPaymentMethod.getValue());
        transaction.setItemQuantity(quantity);
        transaction.setItemPrice(itemPrice);
        transaction.setDelFee(delFee);
        transaction.compTotAmount();
        if (transaction.getTotAmount().compareTo(MAX_TOTAL) > 0) {
            throw new InvalidTransactionException("Total cannot be more than " + MAX_TOTAL + ".");
        }
        return transaction;
    }

    private boolean hasError(String error) {
        if (error != null) {
            lblOperationStatus.setText(error);
            return true;
        }
        return false;
    }

    private void cleanAddForm() {
        txtLastName.clear();
        txtFirstName.clear();
        txtContactNumber.clear();
        txtDeliveryAddress.clear();
        txtItemName.clear();
        txtItemPrice.clear();
        txtItemQuantity.clear();
        txtDeliveryFee.clear();
        cbPaymentMethod.setValue("GCash");
        cbTransactionStatus.setValue("Pending");
    }

    private void cleanUpdForm() {
        transactionToUpdate = null;
        txtUpdTransactionID.clear();
        txtUpdLastName.clear();
        txtUpdFirstName.clear();
        txtUpdContactNumber.clear();
        cbUpdStatus.setValue("Pending");
    }

    private void cleanDltForm() {
        transactionToDelete = null;
        txtDltTransactionID.clear();
        lblDltMessage.setText("Message");
    }
}