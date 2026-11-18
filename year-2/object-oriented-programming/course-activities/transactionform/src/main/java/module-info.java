module com.transactionfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.transactionfx to javafx.fxml;
    exports com.transactionfx;
}