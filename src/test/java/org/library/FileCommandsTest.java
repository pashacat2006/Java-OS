package org.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.library.FileTypes.Text;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.FileCommands;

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
        FileCommands.register(commands, fs);
    }

    private void run(String line) {
        String[] parts = Main.splitCommand(line);
        Command command = commands.get(parts[0]);
        assertEquals(Permissions.GUEST, command.getPermission());
        command.action(Arrays.copyOfRange(parts, 1, parts.length));
    }

    @Test
    void navigation() {
        run("mdir -name Мои файлы");
        run("cd \"Мои файлы\"");
        run("mkdir a/b");
        run("cd a/b");
        assertEquals("~/Мои файлы/a/b", fs.getPromptPath());
        run("cd ..");
        assertEquals("~/Мои файлы/a", fs.getPromptPath());
        run("cd /");
        assertEquals("~", fs.getPromptPath());
        run("cd \"~/Мои файлы\"");
        assertEquals("~/Мои файлы", fs.getPromptPath());
    }

    @Test
    void fileLifecycle() throws IOException {
        run("cfile -t text -n \"мои заметки\" -v первый текст");
        Path file = root.resolve("мои заметки.txt");
        run("cfile -n \"мои заметки\" -v потеря");
        assertEquals("первый текст", Files.readString(file));
        run("edit \"мои заметки.txt\" \"два  пробела\"");
        run("append -n \"мои заметки.txt\" -v ещё строка");
        run("cp \"мои заметки.txt\" copy.txt");
        run("mv copy.txt renamed.txt");
        assertFalse(Files.exists(root.resolve("copy.txt")));
        assertEquals("два  пробела\nещё строка", Files.readString(root.resolve("renamed.txt")));
        run("edit \"мои заметки.txt\" \"\"");
        assertEquals("", Files.readString(file));
        run("rm \"мои заметки.txt\"");
        assertFalse(Files.exists(file));
    }

    @Test
    void protectDiskAndCurrentDirectory() {
        run("mkdir a/b");
        run("cd a/b");
        run("rm -r /");
        run("rm -r ..");
        run("mv . /moved");
        run("mkdir ../../../outside");
        run("cd ../../..");
        assertEquals("~/a/b", fs.getPromptPath());
        assertFalse(Files.exists(temp.resolve("outside")));
        run("cd");
        run("rm a");
        assertTrue(Files.isDirectory(root.resolve("a/b")));
        run("rm -r a");
        assertFalse(Files.exists(root.resolve("a")));
        assertTrue(Files.isDirectory(root));
    }

    @Test
    void malformedInput() {
        assertNull(Main.splitCommand("cd \"oops"));
        run("rm -r");
        run("edit missing.txt text");
        run("mdir");
        assertFalse(Files.exists(root.resolve("missing.txt")));
    }
}
