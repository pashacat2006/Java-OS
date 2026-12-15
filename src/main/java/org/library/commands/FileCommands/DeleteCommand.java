package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.commands.Flags;

import java.io.IOException;

public class DeleteCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "del";
    }

    @Override
    public String getLore() {
        return "-n <путь> [-r] — удалить, с -r также всё содержимое папки";
    }

    @Override
    public void action(String[] args) {
        try {
            var flags = Flags.parse(args, "-n", "-r?");
            Main.fs.delete(flags.get("-n"), flags.containsKey("-r"));
        } catch (java.nio.file.DirectoryNotEmptyException e) {
            System.out.println("Папка не пуста. Для удаления с содержимым используйте del -n <путь> -r");
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
