package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class CopyFileCommand implements Command {
    private final FileSystem fs;

    public CopyFileCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "cp";
    }

    @Override
    public String getLore() {
        return "-n <файл> -d <новый путь> — скопировать файл";
    }

    @Override
    public void action(String[] args) throws IOException {
        var flags = Flags.parse(args, "-n", "-d");
        fs.copyFile(flags.get("-n"), flags.get("-d"));
    }
}
