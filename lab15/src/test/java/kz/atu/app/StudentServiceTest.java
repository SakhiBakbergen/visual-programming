package kz.atu.app;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import kz.atu.app.repository.StudentRepository;
import kz.atu.app.service.StudentService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class StudentServiceTest {
    @TempDir Path dir;
    StudentService service;

    StudentService open() throws Exception {
        return new StudentService(new StudentRepository(dir.resolve("s.tsv")));
    }

    @BeforeEach void setUp() throws Exception { service = open(); }

    @Test void demoData() { assertEquals(3, service.search("", null).size()); }

    @Test void addPersists() throws Exception {
        service.add("Иван Петров", "ИС-1", 1, "3,5");
        assertEquals(1, open().search("Петров", null).size());
    }

    @Test void updatePersists() throws Exception {
        var s = service.search("Мария", null).get(0);
        service.update(StudentService.validate(s.id(), "Мария Ли", s.group(), 3, "4"));
        assertEquals(1, open().search("Мария Ли", 3).size());
    }

    @Test void deletePersists() throws Exception {
        service.delete(service.search("Мария", null).get(0).id());
        assertTrue(open().search("Мария", null).isEmpty());
    }

    @Test void filterByCourse() { assertEquals(2, service.search("", 3).size()); }

    @Test void rejectsEmptyName() { assertInvalid("", 1, "3"); }

    @Test void rejectsBadCourse() { assertInvalid("Иван", 5, "3"); }

    @Test void rejectsBadGpa() {
        assertInvalid("Иван", 1, "abc");
        assertInvalid("Иван", 1, "4.5");
        assertInvalid("Иван", 1, "NaN");
    }

    @Test void damagedFileReported() throws Exception {
        Files.writeString(dir.resolve("s.tsv"), "мусор");
        assertThrows(java.io.IOException.class, this::open);
    }

    void assertInvalid(String name, int course, String gpa) {
        assertThrows(IllegalArgumentException.class,
                () -> StudentService.validate("1", name, "ИС-1", course, gpa));
    }
}
