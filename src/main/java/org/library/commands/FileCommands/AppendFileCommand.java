package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class AppendFileCommand implements Command {
    private final FileSystem fs;

    public AppendFileCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "append";
    }

    @Override
    public String getLore() {
        return "-n <путь> -v <текст> — добавить строку";
    }

    @Override
    public void action(String[] args) throws IOException {
        var flags = Flags.parse(args, "-n", "-v");
        fs.appendFile(flags.get("-n"), flags.get("-v"));
    }
}
