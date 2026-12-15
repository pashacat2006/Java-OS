package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class RenameCommand implements Command {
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
    public void action(String[] args) {
        try {
            var flags = Flags.parse(args, "-n", "-d");
            Main.fs.move(flags.get("-n"), flags.get("-d"));
        } catch (java.nio.file.FileAlreadyExistsException e) {
            System.out.println("Такой файл или папка уже существует");
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
