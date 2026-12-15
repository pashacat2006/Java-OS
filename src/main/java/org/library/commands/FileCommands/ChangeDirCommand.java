package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class ChangeDirCommand implements Command {
    private final FileSystem fs;

    public ChangeDirCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "move";
    }

    @Override
    public String getLore() {
        return "-n <путь> — перейти в папку, .. — вверх, / — в корень";
    }

    @Override
    public void action(String[] args) throws IOException {
        var flags = Flags.parse(args, "-n");
        fs.changeDir(flags.get("-n"));
    }
}
