package kz.atu.app.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import kz.atu.app.model.Student;

/** Хранит данные в текстовом файле UTF-8, поля разделены табуляцией. */
public class StudentRepository {
    private final Path file;

    public StudentRepository(Path file) { this.file = file; }

    public boolean exists() { return Files.exists(file); }

    public List<Student> load() throws IOException {
        List<Student> list = new ArrayList<>();
        if (!exists()) return list;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String[] p = line.split("\t");
            try {
                list.add(new Student(p[0], p[1], p[2], Integer.parseInt(p[3]), Double.parseDouble(p[4])));
            } catch (RuntimeException e) {
                throw new IOException("Повреждён файл данных: " + file, e);
            }
        }
        return list;
    }

    public void save(List<Student> list) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        List<String> lines = list.stream().map(s -> String.join("\t", s.id(), s.name(), s.group(),
                String.valueOf(s.course()), String.valueOf(s.gpa()))).toList();
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
