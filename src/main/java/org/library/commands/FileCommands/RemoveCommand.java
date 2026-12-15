package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class RemoveCommand implements Command {
    private final FileSystem fs;

    public RemoveCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "rm";
    }

    @Override
    public String getLore() {
        return "-n <путь> [-r] — удалить, с -r также всё содержимое папки";
    }

    @Override
    public void action(String[] args) throws IOException {
        var flags = Flags.parse(args, "-n", "-r?");
        fs.delete(flags.get("-n"), flags.containsKey("-r"));
    }
}
