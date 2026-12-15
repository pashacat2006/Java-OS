package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.commands.Flags;

public class PrintPathCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "pwd";
    }

    @Override
    public String getLore() {
        return "показать текущий путь";
    }

    @Override
    public void action(String[] args) {
        try {
            Flags.parse(args);
            System.out.println(Main.fs.getPromptPath());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
