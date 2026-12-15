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
        run("mdir -name Мои файлы");
        run("cd -n \"Мои файлы\"");
        run("mkdir -n a/b");
        run("cd -n a/b");
        assertEquals("~/Мои файлы/a/b", fs.getPromptPath());
        run("cd -n ..");
        assertEquals("~/Мои файлы/a", fs.getPromptPath());
        run("cd -n /");
        assertEquals("~", fs.getPromptPath());
        run("cd -n \"~/Мои файлы\"");
        assertEquals("~/Мои файлы", fs.getPromptPath());
    }

    @Test
    void fileLifecycle() throws IOException {
        run("cfile -t text -n \"мои заметки\" -v первый текст");
        Path file = root.resolve("мои заметки.txt");
        run("cfile -n \"мои заметки\" -v потеря");
        assertEquals("первый текст", Files.readString(file));
        run("edit -n \"мои заметки.txt\" -v \"два  пробела\"");
        run("append -n \"мои заметки.txt\" -v ещё строка");
        run("cp -n \"мои заметки.txt\" -d copy.txt");
        run("mv -n copy.txt -destination renamed.txt");
        assertFalse(Files.exists(root.resolve("copy.txt")));
        assertEquals("два  пробела\nещё строка", Files.readString(root.resolve("renamed.txt")));
        run("edit -n \"мои заметки.txt\" -v \"\"");
        assertEquals("", Files.readString(file));
        run("rm -n \"мои заметки.txt\"");
        assertFalse(Files.exists(file));
    }

    @Test
    void protectDiskAndCurrentDirectory() {
        run("mkdir -n a/b");
        run("cd -n a/b");
        run("rm -r -n /");
        run("rm -r -n ..");
        run("mv -n . -d /moved");
        run("mkdir -n ../../../outside");
        run("cd -n ../../..");
        assertEquals("~/a/b", fs.getPromptPath());
        assertFalse(Files.exists(temp.resolve("outside")));
        run("cd -n /");
        run("rm -n a");
        assertTrue(Files.isDirectory(root.resolve("a/b")));
        run("rm -r -n a");
        assertFalse(Files.exists(root.resolve("a")));
        assertTrue(Files.isDirectory(root));
    }

    @Test
    void rejectPositionalArgumentsAndInvalidFlags() throws IOException {
        run("cfile -value исходный текст -name test");
        Path file = root.resolve("test.txt");
        run("rm test.txt");
        run("rm -r test.txt");
        run("rm -n test.txt -unknown");
        run("edit -n test.txt -v");
        run("edit test.txt замена");
        run("mv -n test.txt");
        run("mkdir folder");
        assertEquals("исходный текст", Files.readString(file));
        assertFalse(Files.exists(root.resolve("folder")));
        run("rm -name test.txt");
        assertFalse(Files.exists(file));
    }

    @Test
    void malformedInput() {
        assertNull(Main.splitCommand("cd \"oops"));
        run("rm -r");
        run("edit -n missing.txt -v text");
        run("mdir");
        assertFalse(Files.exists(root.resolve("missing.txt")));
    }
}
