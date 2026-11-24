module proyecto_Desarrollo3 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports app;
    opens app to javafx.fxml;
    opens controladores to javafx.fxml;
}