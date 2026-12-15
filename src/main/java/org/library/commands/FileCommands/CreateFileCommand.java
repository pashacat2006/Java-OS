package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;
import org.library.FileTypes.Text;

import java.util.Locale;
import java.util.Set;

import java.io.IOException;

public class CreateFileCommand implements Command {
    private final FileSystem fs;

    public CreateFileCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "cfile";
    }

    @Override
    public String getLore() {
        return "-n <имя> [-t txt] [-v текст] — создать файл .txt или заменить текст через -v";
    }

    @Override
    public void action(String[] args) throws IOException {
        var flags = Flags.parse(args, "-n", "-t?", "-v?");
        String type = flags.getOrDefault("-t", "txt").toLowerCase(Locale.ROOT);
        if (!Set.of("txt", ".txt", "text").contains(type)) {
            throw new IllegalArgumentException("Неизвестный тип файла " + type);
        }
        fs.writeFile(flags.get("-n"), new Text(), flags.getOrDefault("-v", ""), flags.containsKey("-v"));
    }
}
