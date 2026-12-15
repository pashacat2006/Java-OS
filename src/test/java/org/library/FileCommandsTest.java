package org.library;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class FileCommandsTest {
    @TempDir Path temp;

    private String run(String... lines) throws Exception {
        Path classes = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Process terminal = new ProcessBuilder(ProcessHandle.current().info().command().orElseThrow(),
                "-Dstdout.encoding=UTF-8", "-cp", classes.toString(), "org.library.Main")
                .directory(temp.toFile()).redirectErrorStream(true).start();
        try (var input = terminal.getOutputStream()) {
            input.write((String.join("\n", lines) + "\nstop\n").getBytes(UTF_8));
        }
        String output = new String(terminal.getInputStream().readAllBytes(), UTF_8);
        assertEquals(0, terminal.waitFor(), output);
        return output;
    }

    @Test
    void navigation() throws Exception {
        String output = run("cdir -name Мои файлы", "move -n \"Мои файлы\"", "cdir -n a/b",
                "move -n a/b", "move -n ..", "move -n /", "move -n \"~/Мои файлы\"", "pwd");
        assertTrue(output.contains("JavaOs~/Мои файлы/a/b> JavaOs~/Мои файлы/a> JavaOs~> JavaOs~/Мои файлы>"), output);
    }

    @Test
    void fileLifecycle() throws Exception {
        Path root = temp.resolve("JavaOs_Disk");
        Path file = root.resolve("мои заметки.txt");
        run("cfile -t text -n \"мои заметки\" -v первый текст", "cfile -n \"мои заметки\"");
        assertEquals("первый текст", Files.readString(file));
        run("cfile -n \"мои заметки.txt\" -v \"два  пробела\"",
                "add -n \"мои заметки.txt\" -v ещё строка",
                "cp -n \"мои заметки.txt\" -d copy.txt",
                "rne -n copy.txt -destination renamed.txt",
                "cfile -n \"мои заметки.txt\" -v \"\"");
        assertFalse(Files.exists(root.resolve("copy.txt")));
        assertEquals("два  пробела\nещё строка", Files.readString(root.resolve("renamed.txt")));
        assertEquals("", Files.readString(file));
        run("del -n \"мои заметки.txt\"");
        assertFalse(Files.exists(file));
    }

    @Test
    void protectDiskAndCurrentDirectory() throws Exception {
        Path root = temp.resolve("JavaOs_Disk");
        String output = run("cdir -n a/b", "move -n a/b", "del -r -n /", "del -r -n ..",
                "rne -n . -d /moved", "cdir -n ../../../outside", "move -n ../../..", "pwd",
                "move -n /", "del -n a");
        assertTrue(output.contains("JavaOs~/a/b> ~/a/b"), output);
        assertFalse(Files.exists(temp.resolve("outside")));
        assertTrue(Files.isDirectory(root.resolve("a/b")));
        run("del -r -n a");
        assertFalse(Files.exists(root.resolve("a")));
        assertTrue(Files.isDirectory(root));
    }

    @Test
    void rejectPositionalArgumentsAndInvalidFlags() throws Exception {
        Path root = temp.resolve("JavaOs_Disk");
        Path file = root.resolve("test.txt");
        run("cfile -value исходный текст -name test", "del test.txt", "del -r test.txt",
                "del -n test.txt -unknown", "cfile -n test.txt -v", "cfile test.txt замена",
                "rne -n test.txt", "cdir folder");
        assertEquals("исходный текст", Files.readString(file));
        assertFalse(Files.exists(root.resolve("folder")));
        run("del -name test.txt");
        assertFalse(Files.exists(file));
    }

    @Test
    void malformedInput() throws Exception {
        String output = run("move \"oops", "del -r", "add -n missing.txt -v text", "cdir", "pwd");
        assertTrue(output.contains("Закройте двойные кавычки"));
        assertTrue(output.contains("JavaOs~> ~"));
        assertFalse(Files.exists(temp.resolve("JavaOs_Disk/missing.txt")));
    }
}
