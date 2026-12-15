package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;

import java.io.IOException;

public class ReadFileCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "read";
    }

    @Override
    public String getLore() {
        return "-n <путь> — прочитать файл";
    }

    @Override
    public void action(String[] args) {
        try {
            if (args.length < 2 || !(args[0].equalsIgnoreCase("-n") || args[0].equalsIgnoreCase("-name"))) {
                throw new IllegalArgumentException(getName() + " " + getLore());
            }
            for (int i = 1; i < args.length; i++) {
                if (args[i].startsWith("-")) throw new IllegalArgumentException("Неизвестный аргумент " + args[i]);
            }
            String name = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
            Main.fs.readFile(name);
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
