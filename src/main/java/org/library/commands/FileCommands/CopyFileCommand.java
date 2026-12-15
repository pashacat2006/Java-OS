package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class CopyFileCommand implements Command {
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
    public void action(String[] args) {
        try {
            var flags = Flags.parse(args, "-n", "-d");
            Main.fs.copyFile(flags.get("-n"), flags.get("-d"));
        } catch (java.nio.file.FileAlreadyExistsException e) {
            System.out.println("Такой файл или папка уже существует");
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
