package kz.atu.lab13;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;

/** Второй экран: тот же EmployeeCard, тот же FXML и CSS. */
public class SecondScreen {

    public void show() {
        FlowPane pane = new FlowPane(12, 12);
        pane.setPadding(new Insets(12));

        pane.getChildren().addAll(
                create("Кузнецов Алексей Олегович", "Бухгалтер", "Бухгалтерия"),
                create("Ахметова Айгерим Маратовна", "Дизайнер", null)); // null -> «Не указано»

        Scene scene = new Scene(pane, 560, 260);
        scene.getStylesheets().add(
                getClass().getResource("styles.css").toExternalForm());

        Stage stage = new Stage();
        stage.setTitle("Второй экран");
        stage.setScene(scene);
        stage.show();
    }

    private EmployeeCard create(String name, String position, String department) {
        EmployeeCard card = new EmployeeCard();
        card.setFullName(name);
        card.setPosition(position);
        card.setDepartment(department);
        card.setOnDetails(e -> new Alert(Alert.AlertType.INFORMATION,
                card.getFullName() + " / " + card.getPosition() + " / " + card.getDepartment())
                .showAndWait());
        card.setOnDelete(e -> pane(card).getChildren().remove(card));
        return card;
    }

    private FlowPane pane(EmployeeCard card) {
        return (FlowPane) card.getParent();
    }
}
