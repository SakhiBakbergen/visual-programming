module kz.atu.app {
    requires javafx.controls;
    requires javafx.fxml;
    opens kz.atu.app.controller to javafx.fxml;
    exports kz.atu.app;
}
