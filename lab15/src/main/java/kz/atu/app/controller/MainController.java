package kz.atu.app.controller;

import java.io.IOException;
import java.nio.file.Path;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.*;
import kz.atu.app.MainApp;
import kz.atu.app.model.Student;
import kz.atu.app.repository.StudentRepository;
import kz.atu.app.service.StudentService;

public class MainController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> courseFilter;
    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, String> nameColumn, groupColumn;
    @FXML private TableColumn<Student, Number> courseColumn, gpaColumn;
    @FXML private Button addButton, editButton, deleteButton;
    private StudentService service;

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().name()));
        groupColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().group()));
        courseColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().course()));
        gpaColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().gpa()));
        courseFilter.getItems().addAll("Все курсы", "1", "2", "3", "4");
        courseFilter.getSelectionModel().selectFirst();
        searchField.textProperty().addListener((o, a, b) -> refresh());
        courseFilter.valueProperty().addListener((o, a, b) -> refresh());
        var none = table.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(none);
        deleteButton.disableProperty().bind(none);
        try {
            Path file = Path.of(System.getProperty("user.home"), ".student-catalog", "students.tsv");
            service = new StudentService(new StudentRepository(file));
            refresh();
        } catch (IOException e) {
            addButton.setDisable(true);
            error(e.getMessage());
        }
    }

    private void refresh() {
        if (service == null) return;
        int index = courseFilter.getSelectionModel().getSelectedIndex();
        table.getItems().setAll(service.search(searchField.getText(), index <= 0 ? null : index));
        table.getSelectionModel().clearSelection();
        table.sort();
    }

    @FXML private void onAdd() { openForm(null); }

    @FXML private void onEdit() { openForm(table.getSelectionModel().getSelectedItem()); }

    @FXML
    private void onDelete() {
        Student s = table.getSelectionModel().getSelectedItem();
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Удалить: " + s.name() + "?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            service.delete(s.id());
            refresh();
        } catch (IOException e) {
            error("Не удалось сохранить: " + e.getMessage());
        }
    }

    private void openForm(Student student) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("student-form.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(student == null ? "Новый студент" : "Изменение");
            stage.initOwner(table.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.getScene().getStylesheets().addAll(table.getScene().getStylesheets());
            loader.<FormController>getController().init(service, student);
            stage.showAndWait();
            refresh();
        } catch (IOException e) {
            error("Не удалось открыть форму: " + e.getMessage());
        }
    }

    private void error(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
