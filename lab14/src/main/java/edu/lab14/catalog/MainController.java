package edu.lab14.catalog;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class MainController {
    private static final String ALL_GROUPS = "Все группы";
    // Заведомо корректные значения для проверки одного поля отдельно от остальных
    private static final String OK_NAME = "Имя";
    private static final String OK_GROUP = "IS-01-01";

    @FXML private Label lblNameCaption, lblGroupCaption, lblGpaCaption, lblSearchCaption, lblFilterCaption;
    @FXML private Label lblNameError, lblGroupError, lblGpaError, lblStatus;
    @FXML private TextField txtName, txtGroup, txtGpa, txtSearch;
    @FXML private Button btnAdd, btnUpdate, btnDelete, btnClear, btnResetFilter;
    @FXML private ComboBox<String> cmbGroupFilter;
    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, String> colName, colGroup, colGpa;

    private final StudentService service = new StudentService();
    private final ObservableList<Student> masterList = FXCollections.observableArrayList();
    private FilteredList<Student> filtered;

    /** Данные формы после успешной проверки. */
    private record FormData(String name, String group, double gpa) { }

    @FXML
    private void initialize() {
        // Подписи связаны с полями: Alt+буква переводит фокус, экранные дикторы читают подпись
        lblNameCaption.setLabelFor(txtName);
        lblGroupCaption.setLabelFor(txtGroup);
        lblGpaCaption.setLabelFor(txtGpa);
        lblSearchCaption.setLabelFor(txtSearch);
        lblFilterCaption.setLabelFor(cmbGroupFilter);

        colName.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getFullName()));
        colGroup.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getGroup()));
        colGpa.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(String.format(Locale.US, "%.2f", c.getValue().getGpa())));

        filtered = new FilteredList<>(masterList, s -> true);
        SortedList<Student> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        service.seedDemoData();
        refresh();

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, s) -> {
            if (s != null) {
                clearErrors();
                txtName.setText(s.getFullName());
                txtGroup.setText(s.getGroup());
                txtGpa.setText(String.format(Locale.US, "%.2f", s.getGpa()));
            }
        });
        txtSearch.textProperty().addListener((obs, old, v) -> applyFilter());
        cmbGroupFilter.valueProperty().addListener((obs, old, v) -> applyFilter());
        // Enter в последнем поле формы = «Добавить»
        txtGpa.setOnAction(e -> onAdd());

        setStatus("Готово. Записей: " + service.getStudents().size(), false);
    }

    // ---------- обработчики ----------

    @FXML
    private void onAdd() {
        FormData data = validateForm();
        if (data == null) {
            setStatus("Исправьте ошибки в форме — запись не добавлена", true);
            return;
        }
        try {
            service.addStudent(data.name(), data.group(), data.gpa());
        } catch (IllegalArgumentException ex) {
            setStatus(ex.getMessage(), true);
            return;
        }
        refresh();
        clearForm();
        setStatus("Студент «" + data.name() + "» добавлен", false);
        txtName.requestFocus();
    }

    @FXML
    private void onUpdate() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            warn("Выберите студента в таблице, чтобы изменить запись.");
            return;
        }
        FormData data = validateForm();
        if (data == null) {
            setStatus("Исправьте ошибки в форме — запись не изменена", true);
            return;
        }
        try {
            service.updateStudent(selected.getId(), data.name(), data.group(), data.gpa());
        } catch (IllegalArgumentException ex) {
            setStatus(ex.getMessage(), true);
            return;
        }
        refresh();
        setStatus("Запись изменена: " + data.name(), false);
    }

    @FXML
    private void onDelete() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            warn("Выберите студента в таблице, чтобы удалить запись.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить студента «" + selected.getFullName() + "»?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            service.deleteStudent(selected.getId());
            refresh();
            clearForm();
            setStatus("Студент «" + selected.getFullName() + "» удалён", false);
        } else {
            setStatus("Удаление отменено", false);
        }
    }

    @FXML
    private void onClearForm() {
        table.getSelectionModel().clearSelection();
        clearForm();
        setStatus("Форма очищена", false);
        txtName.requestFocus();
    }

    @FXML
    private void onResetFilter() {
        txtSearch.clear();
        cmbGroupFilter.setValue(ALL_GROUPS);
        applyFilter();
        setStatus("Фильтр сброшен. Показано записей: " + filtered.size(), false);
    }

    // ---------- вспомогательные методы ----------

    /** Проверяет все поля, показывает ошибки рядом с полями, ставит фокус на первое проблемное. */
    private FormData validateForm() {
        clearErrors();
        double[] gpa = new double[1];
        boolean nameOk = fieldOk(() -> StudentService.validate(txtName.getText(), OK_GROUP, 0), lblNameError, txtName);
        boolean groupOk = fieldOk(() -> StudentService.validate(OK_NAME, txtGroup.getText(), 0), lblGroupError, txtGroup);
        boolean gpaOk = fieldOk(() -> {
            gpa[0] = StudentService.parseGpa(txtGpa.getText());
            StudentService.validate(OK_NAME, OK_GROUP, gpa[0]);
        }, lblGpaError, txtGpa);

        if (!nameOk) { txtName.requestFocus(); return null; }
        if (!groupOk) { txtGroup.requestFocus(); return null; }
        if (!gpaOk) { txtGpa.requestFocus(); txtGpa.selectAll(); return null; }
        return new FormData(txtName.getText().trim(), txtGroup.getText().trim(), gpa[0]);
    }

    private boolean fieldOk(Runnable check, Label errorLabel, TextField field) {
        try {
            check.run();
            return true;
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
            field.getStyleClass().add("invalid");
            field.setAccessibleHelp(ex.getMessage());
            return false;
        }
    }

    private void clearErrors() {
        for (Label l : List.of(lblNameError, lblGroupError, lblGpaError)) l.setText("");
        for (TextField f : List.of(txtName, txtGroup, txtGpa)) {
            f.getStyleClass().remove("invalid");
            f.setAccessibleHelp(null);
        }
    }

    private void clearForm() {
        txtName.clear();
        txtGroup.clear();
        txtGpa.clear();
        clearErrors();
    }

    private void refresh() {
        masterList.setAll(service.getStudents());
        String prev = cmbGroupFilter.getValue();
        List<String> items = new ArrayList<>();
        items.add(ALL_GROUPS);
        items.addAll(service.getGroups());
        cmbGroupFilter.setItems(FXCollections.observableArrayList(items));
        cmbGroupFilter.setValue(items.contains(prev) ? prev : ALL_GROUPS);
        applyFilter();
    }

    private void applyFilter() {
        Set<Integer> ids = service.search(txtSearch.getText()).stream()
                .map(Student::getId).collect(Collectors.toSet());
        String group = cmbGroupFilter.getValue();
        boolean allGroups = group == null || group.equals(ALL_GROUPS);
        filtered.setPredicate(s -> ids.contains(s.getId()) && (allGroups || s.getGroup().equals(group)));
        if (lblStatus != null) {
            boolean filterActive = !txtSearch.getText().isBlank() || !allGroups;
            if (filterActive) {
                setStatus("Показано " + filtered.size() + " из " + masterList.size(), false);
            }
        }
    }

    private void warn(String message) {
        setStatus(message, true);
        Alert a = new Alert(Alert.AlertType.WARNING, message, ButtonType.OK);
        a.setTitle("Предупреждение");
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void setStatus(String text, boolean error) {
        lblStatus.setText(text);
        lblStatus.getStyleClass().removeAll("status-ok", "status-error");
        lblStatus.getStyleClass().add(error ? "status-error" : "status-ok");
    }
}
