package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;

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
            String name = null;
            String value = null;
            for (int i = 0; i < args.length;) {
                String flag = args[i++].toLowerCase(java.util.Locale.ROOT);
                int start = i;
                while (i < args.length && !args[i].startsWith("-")) i++;
                if (start == i) throw new IllegalArgumentException("Укажите значение для " + flag);
                String text = String.join(" ", java.util.Arrays.copyOfRange(args, start, i));
                switch (flag) {
                    case "-n", "-name" -> {
                        if (name != null) throw new IllegalArgumentException("Повторный флаг -n");
                        name = text;
                    }
                    case "-v", "-value" -> {
                        if (value != null) throw new IllegalArgumentException("Повторный флаг -v");
                        value = text;
                    }
                    default -> throw new IllegalArgumentException("Неизвестный аргумент " + flag);
                }
            }
            if (name == null || name.isBlank() || value == null) {
                throw new IllegalArgumentException(getName() + " " + getLore());
            }
            Main.fs.appendFile(name, value);
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
