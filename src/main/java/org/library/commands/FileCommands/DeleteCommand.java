package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;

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
            String name = null;
            boolean recursive = false;
            for (int i = 0; i < args.length;) {
                String flag = args[i++].toLowerCase(java.util.Locale.ROOT);
                if (flag.equals("-r") || flag.equals("-recursive")) {
                    if (recursive) throw new IllegalArgumentException("Повторный флаг -r");
                    recursive = true;
                    continue;
                }
                int start = i;
                while (i < args.length && !args[i].startsWith("-")) i++;
                if (start == i) throw new IllegalArgumentException("Укажите значение для " + flag);
                String text = String.join(" ", java.util.Arrays.copyOfRange(args, start, i));
                switch (flag) {
                    case "-n", "-name" -> {
                        if (name != null) throw new IllegalArgumentException("Повторный флаг -n");
                        name = text;
                    }
                    default -> throw new IllegalArgumentException("Неизвестный аргумент " + flag);
                }
            }
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException(getName() + " " + getLore());
            }
            Main.fs.delete(name, recursive);
        } catch (java.nio.file.DirectoryNotEmptyException e) {
            System.out.println("Папка не пуста. Для удаления с содержимым используйте del -n <путь> -r");
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
