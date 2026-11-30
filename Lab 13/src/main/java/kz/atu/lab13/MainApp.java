package kz.atu.lab13;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private int counter = 0;

    @Override
    public void start(Stage stage) {
        VBox list = new VBox(12);
        list.setPadding(new Insets(12));

        addCard(list, "Иванов Иван Иванович", "Ведущий разработчик", "Отдел разработки");
        addCard(list, "Петров Пётр Петрович", "Системный администратор", "ИТ-отдел");
        addCard(list, "Сидорова Анна Сергеевна", "Менеджер по персоналу", "Отдел кадров");

        Button addButton = new Button("Добавить сотрудника");
        addButton.setOnAction(e -> {
            counter++;
            addCard(list, "Новый сотрудник " + counter, "Стажёр", "Отдел разработки");
        });

        Button secondButton = new Button("Второй экран");
        secondButton.setOnAction(e -> new SecondScreen().show());

        HBox toolbar = new HBox(8, addButton, secondButton);
        toolbar.setPadding(new Insets(10));

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);

        BorderPane root = new BorderPane();
        root.setTop(toolbar);
        root.setCenter(scroll);

        Scene scene = new Scene(root, 560, 520);
        scene.getStylesheets().add(
                getClass().getResource("styles.css").toExternalForm());

        stage.setTitle("Каталог сотрудников");
        stage.setScene(scene);
        stage.show();
    }

    private void addCard(VBox list, String name, String position, String department) {
        EmployeeCard card = new EmployeeCard();
        card.setFullName(name);
        card.setPosition(position);
        card.setDepartment(department);

        // Данные берутся из самой карточки — выбранного экземпляра
        card.setOnDetails(e -> new Alert(
                Alert.AlertType.INFORMATION,
                card.getFullName() + "\n" + card.getPosition() + "\n" + card.getDepartment()
        ).showAndWait());

        // Удаление выполняет внешний код, а не сама карточка
        card.setOnDelete(e -> list.getChildren().remove(card));

        list.getChildren().add(card);
    }

    public static void main(String[] args) { launch(args); }
}
