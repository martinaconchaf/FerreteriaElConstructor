module com.example.ferreteria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.ferreteria to javafx.fxml;
    exports com.example.ferreteria;
    exports com.example.ferreteria.controller;
    opens com.example.ferreteria.controller to javafx.fxml;
}