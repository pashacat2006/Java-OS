package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;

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
        if (args.length != 0) {
            System.out.println("Команда " + getName() + " не принимает аргументы");
            return;
        }
        System.out.println(Main.fs.getPromptPath());
    }
}
