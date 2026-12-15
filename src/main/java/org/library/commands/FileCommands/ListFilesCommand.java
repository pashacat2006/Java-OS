package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Systems.FileSystem;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class ListFilesCommand implements Command {
    private final FileSystem fs;

    public ListFilesCommand(FileSystem fs) {
        this.fs = fs;
    }

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "ls";
    }

    @Override
    public String getLore() {
        return "показать файлы и папки";
    }

    @Override
    public void action(String[] args) throws IOException {
        Flags.parse(args);
        fs.listFiles();
    }
}
