package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.FileTypes.Text;

import java.util.Locale;
import java.util.Set;

import java.io.IOException;

public class CreateFileCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "cfile";
    }

    @Override
    public String getLore() {
        return "-n <имя> [-t txt] [-v текст] — создать файл .txt или заменить текст через -v";
    }

    @Override
    public void action(String[] args) {
        try {
            String name = null;
            String type = null;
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
                    case "-t", "-type" -> {
                        if (type != null) throw new IllegalArgumentException("Повторный флаг -t");
                        type = text;
                    }
                    case "-v", "-value" -> {
                        if (value != null) throw new IllegalArgumentException("Повторный флаг -v");
                        value = text;
                    }
                    default -> throw new IllegalArgumentException("Неизвестный аргумент " + flag);
                }
            }
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException(getName() + " " + getLore());
            }
            type = type == null ? "txt" : type.toLowerCase(Locale.ROOT);
            if (!Set.of("txt", ".txt", "text").contains(type)) {
                throw new IllegalArgumentException("Неизвестный тип файла " + type);
            }
            Main.fs.writeFile(name, new Text(), value == null ? "" : value, value != null);
        } catch (java.nio.file.FileAlreadyExistsException e) {
            System.out.println("Такой файл или папка уже существует");
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
