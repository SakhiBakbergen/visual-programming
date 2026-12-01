# Лабораторная работа №14 — Каталог студентов (вариант 1: валидация ввода)

Java 17+, JavaFX 21.0.4, JUnit 5.10.2, Maven. IntelliJ IDEA Community 2024.2.0.2.

## Запуск
1. File → Open → выбрать папку проекта (файл pom.xml), «Trust Project», дождаться загрузки Maven-зависимостей.
2. File → Project Structure → Project SDK: JDK 17 или новее (подойдёт встроенный JBR 21).
3. Запуск приложения: панель Maven → Plugins → javafx → `javafx:run`
   (или в терминале: `mvn javafx:run`).
4. Тесты: панель Maven → Lifecycle → `test` (или ПКМ на `src/test/java` → Run 'All Tests').

## Git
    git init
    git add .
    git commit -m "Исходная версия"
    git checkout -b lab14-ux
