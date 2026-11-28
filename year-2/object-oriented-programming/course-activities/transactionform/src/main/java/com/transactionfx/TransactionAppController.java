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
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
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
    @FXML
    private TextField txtUpdDelAddress;
    @FXML
    private TextField txtUpdItem;
    @FXML
    private TextField txtUpdQuantity;
    @FXML
    private TextField txtUpdPrice;
    @FXML
    private TextField txtUpdDelFee;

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
    @FXML
    private ComboBox<String> cbUpdPayMethod;

    // date pickers
    @FXML
    private DatePicker dpTranDate;
    @FXML
    private DatePicker dpUpdDate;
        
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
        setupDatePickers();
        setupColumns();
        transactions = new ArrayList<>();
        reloadTransactions();
        setupSelectionListener();
    }

    private void setupComboBoxes() {
        cbPaymentMethod.getItems().addAll("GCash", "Cash");
        cbTransactionStatus.getItems().addAll("Pending", "Settled");
        cbUpdStatus.getItems().addAll("Pending", "Settled");
        cbUpdPayMethod.getItems().addAll("GCash", "Cash");
        cbSearch.getItems().addAll("ID", "Last Name");
        cbPaymentMethod.setValue("GCash");
        cbTransactionStatus.setValue("Pending");
        cbUpdStatus.setValue("Pending");
        cbUpdPayMethod.setValue("GCash");
        cbSearch.setValue("ID");
    }

    private void setupDatePickers() {
        dpTranDate.setValue(LocalDate.now());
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
            if (newTransaction != null) {
                lblOperationStatus.setText("Transaction #" + newTransaction.getRecordID()
                        + " selected. Click Update Record or Delete Record to continue.");
            }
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
        showTransactions(transactions);
    }

    private void showPage(VBox chosen) {
        for (VBox pane : panes) {
            pane.setVisible(false);
            pane.setManaged(false);
        }
        chosen.setVisible(true);
        chosen.setManaged(true);
        lblOperationStatus.setText(" ");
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
        Transaction selected = tblTransaction.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtDltTransactionID.setText(String.valueOf(selected.getRecordID()));
            searchDltButtonClicked(event);
        } else {
            lblOperationStatus.setText("Enter a Transaction ID and press Search, or select a row in View List first.");
        }
    }

    @FXML
    void exitApplicationButtonClicked(ActionEvent event) {
        Platform.exit();
    }

    @FXML
    void updateRecordButtonClicked(ActionEvent event) {
        showPage(updateRecordPane);
        Transaction selected = tblTransaction.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtUpdTransactionID.setText(String.valueOf(selected.getRecordID()));
            updateSearchButtonClicked(event);
        } else {
            lblOperationStatus.setText("Enter a Transaction ID and press Search, or select a row in View List first.");
        }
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
        LocalDate tranDate = dpTranDate.getValue();
        String cusLastName = txtLastName.getText().trim();
        String cusFirstName = txtFirstName.getText().trim();
        String cusConNum = txtContactNumber.getText().trim();
        String delAddress = txtDeliveryAddress.getText().trim();
        String itemName = txtItemName.getText().trim();
        String quantityText = txtItemQuantity.getText().trim();
        String itemPriceText = txtItemPrice.getText().trim();
        String delFeeText = txtDeliveryFee.getText().trim();

        if (hasError(validateInputs(tranDate, cusLastName, cusFirstName, cusConNum, delAddress, itemName,
                quantityText, itemPriceText, delFeeText))) {
            return;
        }

        // setting the new record using the inputs
        Transaction newTransaction;
        try {
            newTransaction = buildTransaction(tranDate, cusLastName, cusFirstName, cusConNum, delAddress, itemName,
                    Integer.parseInt(quantityText), new BigDecimal(itemPriceText), new BigDecimal(delFeeText),
                    cbPaymentMethod.getValue(), cbTransactionStatus.getValue());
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
            dpUpdDate.setValue(transactionToUpdate.getTranDate());
            txtUpdDelAddress.setText(transactionToUpdate.getDelAddress());
            txtUpdItem.setText(transactionToUpdate.getItem());
            txtUpdQuantity.setText(String.valueOf(transactionToUpdate.getItemQuantity()));
            txtUpdPrice.setText(transactionToUpdate.getItemPrice().toPlainString());
            txtUpdDelFee.setText(transactionToUpdate.getDelFee().toPlainString());
            cbUpdPayMethod.setValue(transactionToUpdate.getPayMethod());
            lblOperationStatus.setText("Transaction found. Edit the details and press Update.");
        }
    }

    @FXML
    void updateButtonClicked(ActionEvent event) {
        if (transactionToUpdate == null) {
            lblOperationStatus.setText("Search for a transaction first.");
            return;
        }
        LocalDate tranDate = dpUpdDate.getValue();
        String lastName = txtUpdLastName.getText().trim();
        String firstName = txtUpdFirstName.getText().trim();
        String contactNum = txtUpdContactNumber.getText().trim();
        String delAddress = txtUpdDelAddress.getText().trim();
        String itemName = txtUpdItem.getText().trim();
        String quantityText = txtUpdQuantity.getText().trim();
        String itemPriceText = txtUpdPrice.getText().trim();
        String delFeeText = txtUpdDelFee.getText().trim();

        if (hasError(validateInputs(tranDate, lastName, firstName, contactNum, delAddress, itemName,
                quantityText, itemPriceText, delFeeText))) {
            return;
        }

        Transaction updatedTransaction;
        try {
            updatedTransaction = buildTransaction(tranDate, lastName, firstName, contactNum, delAddress, itemName,
                    Integer.parseInt(quantityText), new BigDecimal(itemPriceText), new BigDecimal(delFeeText),
                    cbUpdPayMethod.getValue(), cbUpdStatus.getValue());
        } catch (InvalidTransactionException e) {
            lblOperationStatus.setText(e.getMessage());
            return;
        }
        updatedTransaction.setTranID(transactionToUpdate.getRecordID());

        if (DBConnection.updateTransaction(updatedTransaction)) {
            lblOperationStatus.setText("Transaction updated successfully.");
        } else {
            lblOperationStatus.setText("Transaction update failed.");
        }
        reloadTransactions();
        tblTransaction.getSelectionModel().clearSelection();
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
            lblDltMessage.setText("Transaction # " + transactionToDelete.getRecordID() + ": " + transactionToDelete.getCusFirstName() + " " + transactionToDelete.getCusLastName() + " (" + transactionToDelete.getTranDate() + ")");
            lblOperationStatus.setText("Transaction found. Press Delete to remove it.");
        }
    }

    @FXML
    void deleteButtonClicked(ActionEvent event) {
        if (transactionToDelete == null) {
            lblOperationStatus.setText("Search for a transaction first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete transaction #" + transactionToDelete.getRecordID() + "?",
                ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        if (DBConnection.deleteTransaction(transactionToDelete)) {
            lblOperationStatus.setText("Transaction deleted successfully.");
            reloadTransactions();
        } else {
            lblOperationStatus.setText("Transaction deletion failed.");
        }
        tblTransaction.getSelectionModel().clearSelection();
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

    private Transaction buildTransaction(LocalDate tranDate, String cusLastName, String cusFirstName,
            String cusConNum, String delAddress, String itemName, int quantity, BigDecimal itemPrice,
            BigDecimal delFee, String payMethod, String tranStatus) throws InvalidTransactionException {
        Transaction transaction = new Transaction();
        transaction.setTranDate(tranDate);
        transaction.setCusLastName(cusLastName);
        transaction.setCusFirstName(cusFirstName);
        transaction.setCusConNum(cusConNum);
        transaction.setDelAddress(delAddress);
        transaction.setItem(itemName);
        transaction.setTranStatus(tranStatus);
        transaction.setPayMethod(payMethod);
        transaction.setItemQuantity(quantity);
        transaction.setItemPrice(itemPrice);
        transaction.setDelFee(delFee);
        transaction.compTotAmount();
        if (transaction.getTotAmount().compareTo(MAX_TOTAL) > 0) {
            throw new InvalidTransactionException("Total cannot be more than " + MAX_TOTAL + ".");
        }
        return transaction;
    }

    // Checks every input of a transaction. Returns the first error message, or null if all are valid.
    private String validateInputs(LocalDate tranDate, String lastName, String firstName, String conNum,
            String delAddress, String itemName, String quantityText, String itemPriceText, String delFeeText) {
        String[] errors = {
                TransactionValidator.checkDate("Date", tranDate),
                TransactionValidator.checkString("Last name", lastName, 100),
                TransactionValidator.checkString("First name", firstName, 100),
                TransactionValidator.checkString("Contact number", conNum, 11),
                TransactionValidator.checkDigits("Contact number", conNum),
                TransactionValidator.checkString("Delivery address", delAddress, 255),
                TransactionValidator.checkString("Item name", itemName, 50),
                TransactionValidator.checkWholeNumber("Quantity", quantityText),
                TransactionValidator.checkNumber("Item price", itemPriceText, MAX_TOTAL),
                TransactionValidator.checkNumber("Delivery fee", delFeeText, MAX_FEE)
        };
        for (String error : errors) {
            if (error != null) {
                return error;
            }
        }
        return null;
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
        dpTranDate.setValue(LocalDate.now());
    }

    private void cleanUpdForm() {
        transactionToUpdate = null;
        txtUpdTransactionID.clear();
        txtUpdLastName.clear();
        txtUpdFirstName.clear();
        txtUpdContactNumber.clear();
        txtUpdDelAddress.clear();
        txtUpdItem.clear();
        txtUpdQuantity.clear();
        txtUpdPrice.clear();
        txtUpdDelFee.clear();
        dpUpdDate.setValue(null);
        cbUpdPayMethod.setValue("GCash");
        cbUpdStatus.setValue("Pending");
    }

    private void cleanDltForm() {
        transactionToDelete = null;
        txtDltTransactionID.clear();
        lblDltMessage.setText("Message");
    }
}