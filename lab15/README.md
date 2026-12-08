# Каталог студентов 1.0
JavaFX-приложение: добавление, изменение, удаление, поиск, фильтр по курсу, сохранение.

## Что установить
- JDK 17 или 21 (переменная JAVA_HOME)
- Apache Maven 3.8+ (в PATH)
- VS Code + Extension Pack for Java
- Scene Builder (для редактирования FXML)

## Запуск (терминал VS Code в папке проекта)
    mvn clean test
    mvn javafx:run
    mvn clean package        # JAR в target/

## Runtime image и пакет
    mvn clean javafx:jlink
    target\app\bin\student-catalog.bat      (Windows)
    target/app/bin/student-catalog          (Linux/macOS)
    jpackage --type app-image --name StudentCatalog --module kz.atu.app/kz.atu.app.MainApp --runtime-image target/app --dest release

Windows: запустить release\StudentCatalog\StudentCatalog.exe. Передавать всю папку StudentCatalog.

## Данные
Файл `.student-catalog/students.tsv` в домашней папке пользователя (UTF-8).

## Архитектура
model (Student), repository (файл), service (правила, CRUD, поиск), controller (окна), FXML/CSS в resources.

## UX-чек-лист (отметить после проверки)
- [ ] Кнопки «Изменить» и «Удалить» неактивны без выбора
- [ ] Удаление требует подтверждения
- [ ] Ошибки ввода показаны в форме
- [ ] Enter сохраняет, Esc отменяет
- [ ] Изменение размера окна не ломает интерфейс
- [ ] Данные остаются после перезапуска
