package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class ChangeDirCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "move";
    }

    @Override
    public String getLore() {
        return "-n <путь> — перейти в папку, .. — вверх, / — в корень";
    }

    @Override
    public void action(String[] args) {
        try {
            var flags = Flags.parse(args, "-n");
            Main.fs.changeDir(flags.get("-n"));
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
