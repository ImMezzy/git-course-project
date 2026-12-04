package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ChronicleCliTest {
    @TempDir Path directory;

    @Test void listLimitPrintsLastEntriesInOrder () throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("first", "second", "third"), StandardCharsets.UTF_8);
        String previousFile = System.getProperty("chronicle.file");
        System.setProperty("chronicle.file", file.toString());
        PrintStream previousOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            ChronicleCli.run(new String[]{"list", "--limit", "2"});

            String result = output.toString(StandardCharsets.UTF_8);
            assertEquals("second" + System.lineSeparator()
                    + "third" + System.lineSeparator(), result);
        } finally {
            System.setOut(previousOut);

            if (previousFile == null) {
                System.clearProperty("chronicle.file");
            } else {
                System.setProperty("chronicle.file", previousFile);
            }
        }
    }

    @Test
    void listLimitLargerThanJournalPrintsAllEntries() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("first", "second", "third"), StandardCharsets.UTF_8);
        String previousFile = System.getProperty("chronicle.file");
        System.setProperty("chronicle.file", file.toString());
        PrintStream previousOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            ChronicleCli.run(new String[]{"list", "--limit", "5"});

            String result = output.toString(StandardCharsets.UTF_8);
            assertEquals("first" + System.lineSeparator() + "second" + System.lineSeparator()
                    + "third" + System.lineSeparator(), result);
        } finally {
            System.setOut(previousOut);

            if (previousFile == null) {
                System.clearProperty("chronicle.file");
            } else {
                System.setProperty("chronicle.file", previousFile);
            }
        }
    }

    @Test
    void listLimitOnEmptyJournalPrintsNothing() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of(), StandardCharsets.UTF_8);
        String previousFile = System.getProperty("chronicle.file");
        System.setProperty("chronicle.file", file.toString());
        PrintStream previousOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            ChronicleCli.run(new String[]{"list", "--limit", "2"});

            String result = output.toString(StandardCharsets.UTF_8);
            assertEquals("", result);
        } finally {
            System.setOut(previousOut);

            if (previousFile == null) {
                System.clearProperty("chronicle.file");
            } else {
                System.setProperty("chronicle.file", previousFile);
            }
        }
    }


}
