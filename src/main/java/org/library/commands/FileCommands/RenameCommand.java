package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;

import java.io.IOException;

public class RenameCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "rne";
    }

    @Override
    public String getLore() {
        return "-n <путь> -d <новый путь> — переименовать или переместить";
    }

    @Override
    public void action(String[] args) {
        try {
            String name = null;
            String destination = null;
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
                    case "-d", "-destination" -> {
                        if (destination != null) throw new IllegalArgumentException("Повторный флаг -d");
                        destination = text;
                    }
                    default -> throw new IllegalArgumentException("Неизвестный аргумент " + flag);
                }
            }
            if (name == null || name.isBlank() || destination == null || destination.isBlank()) {
                throw new IllegalArgumentException(getName() + " " + getLore());
            }
            Main.fs.move(name, destination);
        } catch (java.nio.file.FileAlreadyExistsException e) {
            System.out.println("Такой файл или папка уже существует");
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
