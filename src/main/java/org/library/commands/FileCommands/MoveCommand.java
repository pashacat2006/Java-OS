package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class MoveCommand implements Command {
    private final FileSystem fs;

    public MoveCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "mv";
    }

    @Override
    public String getLore() {
        return "-n <путь> -d <новый путь> — переместить или переименовать";
    }

    @Override
    public void action(String[] args) throws IOException {
        var flags = Flags.parse(args, "-n", "-d");
        fs.move(flags.get("-n"), flags.get("-d"));
    }
}
