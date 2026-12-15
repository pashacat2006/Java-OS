package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class ListFilesCommand implements Command {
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
    public void action(String[] args) {
        try {
            Flags.parse(args);
            Main.fs.listFiles();
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
