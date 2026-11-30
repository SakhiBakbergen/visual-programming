package kz.atu.lab13;

import java.io.IOException;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Пользовательский элемент управления «Карточка сотрудника».
 * Корень FXML (fx:root) — сам этот объект, контроллер — тоже он.
 */
public class EmployeeCard extends VBox {

    private static final String EMPTY = "Не указано";

    @FXML private Label nameLabel;
    @FXML private Label positionLabel;
    @FXML private Label departmentLabel;

    // Состояние хранится в экземпляре, а не в static-полях
    private final StringProperty fullName =
            new SimpleStringProperty(this, "fullName", EMPTY);
    private final StringProperty position =
            new SimpleStringProperty(this, "position", EMPTY);
    private final StringProperty department =
            new SimpleStringProperty(this, "department", EMPTY);

    // Собственные события действия
    private final ObjectProperty<EventHandler<ActionEvent>> onDetails =
            new SimpleObjectProperty<>(this, "onDetails");
    private final ObjectProperty<EventHandler<ActionEvent>> onDelete =
            new SimpleObjectProperty<>(this, "onDelete");

    public EmployeeCard() {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("employee-card.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException ex) {
            throw new IllegalStateException("Не удалось загрузить карточку", ex);
        }

        nameLabel.textProperty().bind(fullName);
        positionLabel.textProperty().bind(Bindings.concat("Должность: ", position));
        departmentLabel.textProperty().bind(Bindings.concat("Отдел: ", department));

        // styleClass при незаполненном отделе
        department.addListener((obs, oldV, newV) -> updateDepartmentStyle());
        updateDepartmentStyle();
    }

    private void updateDepartmentStyle() {
        getStyleClass().remove("no-department");
        if (EMPTY.equals(department.get())) {
            getStyleClass().add("no-department");
        }
    }

    /** null и пустые строки заменяются значением по умолчанию. */
    private static String normalize(String value) {
        return (value == null || value.isBlank()) ? EMPTY : value.trim();
    }

    // ---- ФИО ----
    public void setFullName(String value) { fullName.set(normalize(value)); }
    public String getFullName() { return fullName.get(); }
    public StringProperty fullNameProperty() { return fullName; }

    // ---- Должность ----
    public void setPosition(String value) { position.set(normalize(value)); }
    public String getPosition() { return position.get(); }
    public StringProperty positionProperty() { return position; }

    // ---- Отдел ----
    public void setDepartment(String value) { department.set(normalize(value)); }
    public String getDepartment() { return department.get(); }
    public StringProperty departmentProperty() { return department; }

    // ---- События ----
    public void setOnDetails(EventHandler<ActionEvent> handler) { onDetails.set(handler); }
    public EventHandler<ActionEvent> getOnDetails() { return onDetails.get(); }
    public ObjectProperty<EventHandler<ActionEvent>> onDetailsProperty() { return onDetails; }

    public void setOnDelete(EventHandler<ActionEvent> handler) { onDelete.set(handler); }
    public EventHandler<ActionEvent> getOnDelete() { return onDelete.get(); }
    public ObjectProperty<EventHandler<ActionEvent>> onDeleteProperty() { return onDelete; }

    @FXML
    private void handleDetails(ActionEvent event) {
        EventHandler<ActionEvent> handler = onDetails.get();
        if (handler != null) handler.handle(event);
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        // Карточка сама себя не удаляет — только сообщает наружу
        EventHandler<ActionEvent> handler = onDelete.get();
        if (handler != null) handler.handle(event);
    }
}
