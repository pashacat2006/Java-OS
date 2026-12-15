package org.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.library.FileTypes.Text;
import org.library.Systems.FileSystem;
import org.library.commands.Command;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class FileCommandsTest {
    @TempDir Path temp;
    private Path root;
    private FileSystem fs;
    private final Map<String, Command> commands = new HashMap<>();

    @BeforeEach
    void setup() {
        root = temp.resolve("disk");
        fs = new FileSystem(root.toString());
        fs.registerFileType(new Text());
        Main.registerFileCommands(commands, fs);
    }

    private void run(String line) {
        String[] parts = Main.splitCommand(line);
        Command command = commands.get(parts[0]);
        assertEquals(Permissions.GUEST, command.getPermission());
        Main.execute(command, Arrays.copyOfRange(parts, 1, parts.length));
    }

    @Test
    void navigation() {
        run("cdir -name Мои файлы");
        run("move -n \"Мои файлы\"");
        run("cdir -n a/b");
        run("move -n a/b");
        assertEquals("~/Мои файлы/a/b", fs.getPromptPath());
        run("cd -n ..");
        assertEquals("~/Мои файлы/a", fs.getPromptPath());
        run("move -n /");
        assertEquals("~", fs.getPromptPath());
        run("move -n \"~/Мои файлы\"");
        assertEquals("~/Мои файлы", fs.getPromptPath());
    }

    @Test
    void fileLifecycle() throws IOException {
        run("cfile -t text -n \"мои заметки\" -v первый текст");
        Path file = root.resolve("мои заметки.txt");
        run("cfile -n \"мои заметки\"");
        assertEquals("первый текст", Files.readString(file));
        run("cfile -n \"мои заметки.txt\" -v \"два  пробела\"");
        run("add -n \"мои заметки.txt\" -v ещё строка");
        run("cp -n \"мои заметки.txt\" -d copy.txt");
        run("rne -n copy.txt -destination renamed.txt");
        assertFalse(Files.exists(root.resolve("copy.txt")));
        assertEquals("два  пробела\nещё строка", Files.readString(root.resolve("renamed.txt")));
        run("cfile -n \"мои заметки.txt\" -v \"\"");
        assertEquals("", Files.readString(file));
        run("del -n \"мои заметки.txt\"");
        assertFalse(Files.exists(file));
    }

    @Test
    void protectDiskAndCurrentDirectory() {
        run("cdir -n a/b");
        run("move -n a/b");
        run("del -r -n /");
        run("del -r -n ..");
        run("rne -n . -d /moved");
        run("cdir -n ../../../outside");
        run("move -n ../../..");
        assertEquals("~/a/b", fs.getPromptPath());
        assertFalse(Files.exists(temp.resolve("outside")));
        run("move -n /");
        run("del -n a");
        assertTrue(Files.isDirectory(root.resolve("a/b")));
        run("del -r -n a");
        assertFalse(Files.exists(root.resolve("a")));
        assertTrue(Files.isDirectory(root));
    }

    @Test
    void rejectPositionalArgumentsAndInvalidFlags() throws IOException {
        run("cfile -value исходный текст -name test");
        Path file = root.resolve("test.txt");
        run("del test.txt");
        run("del -r test.txt");
        run("del -n test.txt -unknown");
        run("cfile -n test.txt -v");
        run("cfile test.txt замена");
        run("rne -n test.txt");
        run("cdir folder");
        assertEquals("исходный текст", Files.readString(file));
        assertFalse(Files.exists(root.resolve("folder")));
        run("del -name test.txt");
        assertFalse(Files.exists(file));
    }

    @Test
    void malformedInput() {
        assertNull(Main.splitCommand("move \"oops"));
        run("del -r");
        run("add -n missing.txt -v text");
        run("cdir");
        assertFalse(Files.exists(root.resolve("missing.txt")));
    }
}
