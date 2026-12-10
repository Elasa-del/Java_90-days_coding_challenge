package edu.haramaya.cosc3053.day24;

import edu.haramaya.cosc3053.day24.Day24Engine.StudentGrade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Day24EngineTest {

    @TempDir
    Path tempWorkspace;

    @Test
    @DisplayName("Streams CSV rows, skips malformed/failing entries, and sorts descending by score")
    void testCsvStreamFilteringAndSorting() throws IOException {
        Path baseDir = tempWorkspace.resolve("day24_csv_synthesis");

        List<StudentGrade> results = Day24Engine.executeCsvPipeline(baseDir);

        assertEquals(4, results.size());
        assertEquals("Tigist Alemu", results.get(0).name());
        assertEquals("A", results.get(0).letterGrade());
        assertEquals("Yohannes Girma", results.get(3).name());
        assertEquals("D", results.get(3).letterGrade());
    }

    @Test
    @DisplayName("Writes header plus 4 formatted passing rows to passing_honors_report.csv")
    void testOutputCsvFileContents() throws IOException {
        Path baseDir = tempWorkspace.resolve("day24_csv_synthesis");

        Day24Engine.executeCsvPipeline(baseDir);

        Path outputCsv = baseDir.resolve("passing_honors_report.csv");
        assertTrue(Files.isRegularFile(outputCsv));

        List<String> lines = Files.readAllLines(outputCsv, StandardCharsets.UTF_8);
        assertEquals(5, lines.size()); // 1 header + 4 student rows
        assertEquals("student_id,name,course,score,letter_grade", lines.get(0));
        assertEquals("HU-1002,Tigist Alemu,COSC3053,92.0,A", lines.get(1));
    }

    @Test
    @DisplayName("StudentGrade record computes accurate letter grades across boundaries")
    void testLetterGradeBoundaries() {
        assertEquals("A", new StudentGrade("1", "A", "CS", 85.0).letterGrade());
        assertEquals("B", new StudentGrade("2", "B", "CS", 75.0).letterGrade());
        assertEquals("C", new StudentGrade("3", "C", "CS", 65.0).letterGrade());
        assertEquals("D", new StudentGrade("4", "D", "CS", 50.0).letterGrade());
        assertEquals("F", new StudentGrade("5", "F", "CS", 49.9).letterGrade());
    }
}
