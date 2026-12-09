module com.fase {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires java.sql;

    opens com.fase.controller to javafx.fxml;
    exports com.fase;
    exports com.fase.controller;
}