package kz.atu.app.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import kz.atu.app.model.Student;
import kz.atu.app.service.StudentService;

public class FormController {
    @FXML private TextField nameField, groupField, gpaField;
    @FXML private ComboBox<Integer> courseBox;
    @FXML private Label errorLabel;
    private StudentService service;
    private Student student;

    void init(StudentService service, Student student) {
        this.service = service;
        this.student = student;
        courseBox.getItems().addAll(1, 2, 3, 4);
        if (student == null) return;
        nameField.setText(student.name());
        groupField.setText(student.group());
        courseBox.setValue(student.course());
        gpaField.setText(String.valueOf(student.gpa()));
    }

    @FXML
    private void onSave() {
        try {
            Student s = StudentService.validate(student == null ? "new" : student.id(),
                    nameField.getText(), groupField.getText(), courseBox.getValue(), gpaField.getText());
            if (student == null) service.add(s.name(), s.group(), s.course(), String.valueOf(s.gpa()));
            else service.update(s);
            onCancel();
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        } catch (IOException e) {
            errorLabel.setText("Не удалось сохранить файл");
        }
    }

    @FXML
    private void onCancel() {
        ((Stage) nameField.getScene().getWindow()).close();
    }
}
