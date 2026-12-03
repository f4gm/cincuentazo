module com.example.cincuentazo {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.cincuentazo to javafx.fxml;
    opens com.example.cincuentazo.controller to javafx.fxml;

    opens com.example.cincuentazo.model to org.junit.platform.commons;

    exports com.example.cincuentazo;
    opens com.example.cincuentazo.service to org.junit.platform.commons;
}