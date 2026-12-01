package edu.lab14.catalog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Бизнес-логика каталога студентов. Не зависит от JavaFX,
 * поэтому полностью проверяется модульными тестами JUnit 5.
 */
public class StudentService {
    public static final double MIN_GPA = 0.0;
    public static final double MAX_GPA = 4.0;
    public static final int MAX_NAME_LENGTH = 100;
    /** Группа имеет вид IS-ГГ-НН или ИС-ГГ-НН: год 01..MAX_GROUP_YEAR, номер 01..MAX_GROUP_NUMBER. */
    public static final int MAX_GROUP_YEAR = 24;
    public static final int MAX_GROUP_NUMBER = 22;
    // Префикс: IS (латиница) или ИС (кириллица), регистр не важен. \u0418 = И, \u0421 = С
    private static final Pattern GROUP_PATTERN =
            Pattern.compile("(?iu)([I\u0418])([S\u0421C])-(\\d{2})-(\\d{2})");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("\\p{L}[\\p{L}\\s.'\u2019-]*");

    private final List<Student> students = new ArrayList<>();
    private int nextId = 1;

    /** Проверка предметных правил. Бросает IllegalArgumentException с понятным текстом. */
    public static void validate(String fullName, String group, double gpa) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Введите ФИО студента");
        }
        if (fullName.trim().length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("ФИО не должно быть длиннее " + MAX_NAME_LENGTH + " символов");
        }
        if (!NAME_PATTERN.matcher(fullName.trim()).matches()) {
            throw new IllegalArgumentException("ФИО должно содержать только буквы, пробелы, дефис и точку");
        }
        if (group == null || group.isBlank()) {
            throw new IllegalArgumentException("Введите группу");
        }
        Matcher m = GROUP_PATTERN.matcher(group.trim());
        String hint = String.format("Группа в формате IS-ГГ-НН или ИС-ГГ-НН, например IS-24-22 (год 01–%02d, номер 01–%02d)",
                MAX_GROUP_YEAR, MAX_GROUP_NUMBER);
        if (!m.matches()) {
            throw new IllegalArgumentException(hint);
        }
        int year = Integer.parseInt(m.group(3));
        int number = Integer.parseInt(m.group(4));
        if (year < 1 || year > MAX_GROUP_YEAR || number < 1 || number > MAX_GROUP_NUMBER) {
            throw new IllegalArgumentException(hint);
        }
        if (Double.isNaN(gpa) || Double.isInfinite(gpa) || gpa < MIN_GPA || gpa > MAX_GPA) {
            throw new IllegalArgumentException("GPA должен быть в диапазоне от 0.0 до 4.0");
        }
    }

    /** Разбор текста GPA из поля ввода (допускает запятую как разделитель). */
    public static double parseGpa(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Введите GPA (число от 0.0 до 4.0)");
        }
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("GPA должен быть числом, например 3.5", e);
        }
    }

    /** Приводит группу к виду IS-24-22 / ИС-24-22 (заглавные буквы, алфавит как ввёл пользователь). */
    private static String normalizeGroup(String group) {
        Matcher m = GROUP_PATTERN.matcher(group.trim());
        if (!m.matches()) {
            return group.trim().toUpperCase(Locale.ROOT);
        }
        String prefix = m.group(1).equalsIgnoreCase("I") ? "IS" : "\u0418\u0421";
        return prefix + "-" + m.group(3) + "-" + m.group(4);
    }

    public Student addStudent(String fullName, String group, double gpa) {
        validate(fullName, group, gpa);
        Student s = new Student(nextId++, fullName.trim(), normalizeGroup(group), gpa);
        students.add(s);
        return s;
    }

    public Student updateStudent(int id, String fullName, String group, double gpa) {
        validate(fullName, group, gpa);
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == id) {
                Student s = new Student(id, fullName.trim(), normalizeGroup(group), gpa);
                students.set(i, s);
                return s;
            }
        }
        throw new IllegalArgumentException("Студент не найден");
    }

    public boolean deleteStudent(int id) {
        return students.removeIf(s -> s.getId() == id);
    }

    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    /** Поиск без учёта регистра по ФИО и группе. Пустой запрос возвращает всех. */
    public List<Student> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Student> result = new ArrayList<>();
        for (Student s : students) {
            if (q.isEmpty()
                    || s.getFullName().toLowerCase(Locale.ROOT).contains(q)
                    || s.getGroup().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(s);
            }
        }
        return result;
    }

    public List<String> getGroups() {
        TreeSet<String> groups = new TreeSet<>();
        for (Student s : students) groups.add(s.getGroup());
        return new ArrayList<>(groups);
    }

    /** Демонстрационные данные: 12 студентов, 2 группы. */
    public void seedDemoData() {
        String[][] data = {
            {"Алия Нурланова", "IS-24-22", "3.8"}, {"Иван Петров", "IS-24-22", "3.2"},
            {"Мария Ким", "IS-24-22", "4.0"},      {"Данияр Сейтов", "IS-24-22", "2.7"},
            {"Айгерим Бекова", "IS-24-22", "3.5"}, {"Олег Смирнов", "IS-24-22", "0.0"},
            {"Асем Жумабаева", "IS-23-21", "3.9"}, {"Тимур Ахметов", "IS-23-21", "3.1"},
            {"Елена Попова", "IS-23-21", "2.9"},   {"Руслан Омаров", "IS-23-21", "3.6"},
            {"Динара Касымова", "IS-23-21", "3.3"},{"Артём Волков", "IS-23-21", "4.0"}
        };
        for (String[] row : data) {
            addStudent(row[0], row[1], Double.parseDouble(row[2]));
        }
    }
}
