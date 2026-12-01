package edu.lab14.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class StudentServiceTest {
    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService();
    }

    // TC-01
    @Test
    void addsValidStudent() {
        Student s = service.addStudent("Алия Нурланова", "IS-24-22", 3.5);
        assertEquals(1, service.getStudents().size());
        assertEquals("Алия Нурланова", s.getFullName());
    }

    // TC-02
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void rejectsBlankName(String name) {
        assertThrows(IllegalArgumentException.class, () -> service.addStudent(name, "IS-24-22", 3.0));
        assertTrue(service.getStudents().isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void rejectsBlankGroup(String group) {
        assertThrows(IllegalArgumentException.class, () -> service.addStudent("Иван", group, 3.0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ИС-301", "IS-25-22", "ИС-25-22", "ИС-24-23", "IS-24-23", "IS-00-10", "IS-24-00", "IS2422", "IS-4-2", "XX-24-22"})
    void rejectsGroupWithWrongFormat(String group) {
        assertThrows(IllegalArgumentException.class, () -> service.addStudent("Иван", group, 3.0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"IS-24-22", "IS-01-01", "IS-20-10", "is-23-21", "ИС-24-22", "ис-23-21"})
    void acceptsGroupInRange(String group) {
        service.addStudent("Иван", group, 3.0);
        assertEquals(1, service.getStudents().size());
    }

    @Test
    void normalizesGroupKeepingAlphabet() {
        assertEquals("IS-24-22", service.addStudent("Иван", " is-24-22 ", 3.0).getGroup());
        assertEquals("\u0418\u0421-24-22", service.addStudent("Анна", "ис-24-22", 3.0).getGroup());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Иван123", "12345", "Иван!", "-Иван"})
    void rejectsNameWithDigitsOrSymbols(String name) {
        assertThrows(IllegalArgumentException.class, () -> service.addStudent(name, "IS-24-22", 3.0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Анна-Мария Ли", "О'Коннор Шон", "Иван И."})
    void acceptsNamesWithHyphenApostropheDot(String name) {
        service.addStudent(name, "IS-24-22", 3.0);
        assertEquals(1, service.getStudents().size());
    }

    @Test
    void rejectsTooLongName() {
        String longName = "а".repeat(StudentService.MAX_NAME_LENGTH + 1);
        assertThrows(IllegalArgumentException.class, () -> service.addStudent(longName, "IS-24-22", 3.0));
    }

    // TC-03
    @Test
    void rejectsNegativeGpa() {
        assertThrows(IllegalArgumentException.class, () -> service.addStudent("Алия", "IS-24-22", -0.1));
    }

    // TC-04
    @Test
    void acceptsBoundaryGpa() {
        service.addStudent("Алия", "IS-24-22", 0.0);
        service.addStudent("Иван", "IS-23-21", 4.0);
        assertEquals(2, service.getStudents().size());
    }

    // TC-05
    @Test
    void rejectsOutOfRangeGpa() {
        assertThrows(IllegalArgumentException.class, () -> service.addStudent("Алия", "IS-24-22", 4.1));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsNonFiniteGpa(double gpa) {
        assertThrows(IllegalArgumentException.class, () -> service.addStudent("Алия", "IS-24-22", gpa));
    }

    // TC-06
    @Test
    void parseGpaRejectsText() {
        assertThrows(IllegalArgumentException.class, () -> StudentService.parseGpa("abc"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void parseGpaRejectsEmpty(String text) {
        assertThrows(IllegalArgumentException.class, () -> StudentService.parseGpa(text));
    }

    @Test
    void parseGpaAcceptsCommaAndSpaces() {
        assertEquals(3.5, StudentService.parseGpa(" 3,5 "), 1e-9);
        assertEquals(4.0, StudentService.parseGpa("4"), 1e-9);
    }

    @Test
    void trimsNameAndGroup() {
        Student s = service.addStudent("  Алия  ", "  is-24-22 ", 3.0);
        assertEquals("Алия", s.getFullName());
        assertEquals("IS-24-22", s.getGroup());
    }

    // TC-08
    @Test
    void updatesStudent() {
        Student s = service.addStudent("Алия", "IS-24-22", 3.0);
        service.updateStudent(s.getId(), "Алия Н.", "IS-23-21", 3.9);
        Student changed = service.getStudents().get(0);
        assertEquals("Алия Н.", changed.getFullName());
        assertEquals("IS-23-21", changed.getGroup());
        assertEquals(3.9, changed.getGpa(), 1e-9);
    }

    @Test
    void updateWithInvalidGpaKeepsOldData() {
        Student s = service.addStudent("Алия", "IS-24-22", 3.0);
        assertThrows(IllegalArgumentException.class,
                () -> service.updateStudent(s.getId(), "Алия", "IS-24-22", 5.0));
        assertEquals(3.0, service.getStudents().get(0).getGpa(), 1e-9);
    }

    @Test
    void updateUnknownIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> service.updateStudent(999, "Анна", "IS-24-22", 1.0));
    }

    @Test
    void deletesStudent() {
        Student s = service.addStudent("Алия", "IS-24-22", 3.0);
        assertTrue(service.deleteStudent(s.getId()));
        assertTrue(service.getStudents().isEmpty());
        assertFalse(service.deleteStudent(s.getId()));
    }

    // TC-09
    @Test
    void searchIsCaseInsensitive() {
        service.seedDemoData();
        assertEquals(1, service.search("алия").size());
        assertEquals(1, service.search("АЛИЯ").size());
        assertEquals(6, service.search("is-23-21").size());
    }

    // TC-10
    @Test
    void emptySearchReturnsAll() {
        service.seedDemoData();
        assertEquals(12, service.search("").size());
        assertEquals(12, service.search(null).size());
        assertEquals(12, service.search("   ").size());
    }

    @Test
    void searchWithoutMatchesReturnsEmptyList() {
        service.seedDemoData();
        assertTrue(service.search("несуществующий").isEmpty());
    }

    // TC-12
    @Test
    void serviceWorksAfterFailedOperation() {
        assertThrows(IllegalArgumentException.class, () -> service.addStudent("Алия", "IS-24-22", 9.9));
        service.addStudent("Алия", "IS-24-22", 3.0);
        assertEquals(1, service.getStudents().size());
    }

    @Test
    void getStudentsReturnsCopy() {
        service.addStudent("Алия", "IS-24-22", 3.0);
        service.getStudents().clear();
        assertEquals(1, service.getStudents().size());
    }

    @Test
    void demoDataHasTwelveStudentsAndTwoGroups() {
        service.seedDemoData();
        assertEquals(12, service.getStudents().size());
        assertEquals(2, service.getGroups().size());
    }
}
