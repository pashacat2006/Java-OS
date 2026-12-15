package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;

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
        if (args.length != 0) {
            System.out.println("Команда " + getName() + " не принимает аргументы");
            return;
        }
        try {
            Main.fs.listFiles();
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
