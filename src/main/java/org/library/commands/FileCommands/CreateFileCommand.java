package org.library.commands.FileCommands;

import org.library.Permissions;
import org.library.Main;
import org.library.commands.Command;
import org.library.commands.Flags;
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
            var flags = Flags.parse(args, "-n", "-t?", "-v?");
            String type = flags.getOrDefault("-t", "txt").toLowerCase(Locale.ROOT);
            if (!Set.of("txt", ".txt", "text").contains(type)) {
                throw new IllegalArgumentException("Неизвестный тип файла " + type);
            }
            Main.fs.writeFile(flags.get("-n"), new Text(), flags.getOrDefault("-v", ""), flags.containsKey("-v"));
        } catch (java.nio.file.FileAlreadyExistsException e) {
            System.out.println("Такой файл или папка уже существует");
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
