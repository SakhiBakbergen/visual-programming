package kz.atu.app.service;

import java.io.IOException;
import java.util.*;
import kz.atu.app.model.Student;
import kz.atu.app.repository.StudentRepository;

public class StudentService {
    private final StudentRepository repository;
    private List<Student> students;

    public StudentService(StudentRepository repository) throws IOException {
        this.repository = repository;
        boolean firstRun = !repository.exists();
        students = repository.load();
        if (firstRun) {
            add("Айдана Серикова", "ИС-23-1", 3, "3.7");
            add("Данияр Ахметов", "ИС-23-2", 3, "3.2");
            add("Мария Ким", "ВТ-24-1", 2, "3.9");
        }
    }

    public static Student validate(String id, String name, String group, Integer course, String gpa) {
        String n = name == null ? "" : name.trim();
        String g = group == null ? "" : group.trim();
        if (!n.matches("[\\p{L} '\\-]{2,60}")) throw new IllegalArgumentException("ФИО: от 2 до 60 букв");
        if (!g.matches("[\\p{L}\\d\\-]{2,15}")) throw new IllegalArgumentException("Группа: 2–15 букв, цифр или дефисов");
        if (course == null || course < 1 || course > 4) throw new IllegalArgumentException("Курс: от 1 до 4");
        double value;
        try {
            value = Double.parseDouble(gpa.trim().replace(',', '.'));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("GPA должен быть числом");
        }
        if (!(value >= 0 && value <= 4)) throw new IllegalArgumentException("GPA: от 0 до 4");
        return new Student(id, n, g, course, value);
    }

    public List<Student> search(String text, Integer course) {
        String q = text == null ? "" : text.trim().toLowerCase();
        return students.stream()
                .filter(s -> (s.name() + " " + s.group()).toLowerCase().contains(q))
                .filter(s -> course == null || s.course() == course)
                .toList();
    }

    public void add(String name, String group, int course, String gpa) throws IOException {
        List<Student> copy = new ArrayList<>(students);
        copy.add(validate(UUID.randomUUID().toString(), name, group, course, gpa));
        commit(copy);
    }

    public void update(Student changed) throws IOException {
        commit(students.stream().map(s -> s.id().equals(changed.id()) ? changed : s).toList());
    }

    public void delete(String id) throws IOException {
        commit(students.stream().filter(s -> !s.id().equals(id)).toList());
    }

    private void commit(List<Student> next) throws IOException {
        repository.save(next);   // при ошибке список в памяти не меняется
        students = next;
    }
}
