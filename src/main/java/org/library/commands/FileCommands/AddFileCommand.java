package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class AddFileCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "add";
    }

    @Override
    public String getLore() {
        return "-n <путь> -v <текст> — добавить строку";
    }

    @Override
    public void action(String[] args) {
        try {
            var flags = Flags.parse(args, "-n", "-v");
            Main.fs.appendFile(flags.get("-n"), flags.get("-v"));
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
