package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class EditFileCommand implements Command {
    private final FileSystem fs;

    public EditFileCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "edit";
    }

    @Override
    public String getLore() {
        return "-n <путь> -v <текст> — заменить содержимое";
    }

    @Override
    public void action(String[] args) throws IOException {
        var flags = Flags.parse(args, "-n", "-v");
        fs.editFile(flags.get("-n"), flags.get("-v"), false);
    }
}
