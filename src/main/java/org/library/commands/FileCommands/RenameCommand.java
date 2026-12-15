package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class RenameCommand implements Command {
    private final FileSystem fs;

    public RenameCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "rne";
    }

    @Override
    public String getLore() {
        return "-n <путь> -d <новый путь> — переименовать или переместить";
    }

    @Override
    public void action(String[] args) throws IOException {
        var flags = Flags.parse(args, "-n", "-d");
        fs.move(flags.get("-n"), flags.get("-d"));
    }
}
