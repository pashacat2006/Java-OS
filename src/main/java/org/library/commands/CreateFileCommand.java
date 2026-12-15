package org.library.commands;

import org.library.FileTypes.FileType;
import org.library.FileTypes.Text;
import org.library.Main;
import org.library.Permissions;

public class CreateFileCommand implements Command{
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
        return "create file flags -t type -n name -v value";
    }

    @Override
    public void action(String[] args) {
        if (args.length == 0) {
            System.out.println("Использование: cfile -t <тип> -n <имя> -v <значение>");
            return;
        }

        String typeStr = "txt";
        String name = "";
        String value = "";

        String currentFlag = "";

        for (String arg : args) {
            if (arg.startsWith("-")) {
                currentFlag = arg.toLowerCase();
            } else {
                if (currentFlag.equals("-t") || currentFlag.equals("-type")) {
                    typeStr = arg.toLowerCase();
                } else if (currentFlag.equals("-n") || currentFlag.equals("-name")) {
                    name = arg;
                } else if (currentFlag.equals("-v") || currentFlag.equals("-value")) {
                    value += arg + " ";
                }
            }
        }

        if (name.isEmpty()) {
            System.out.println("Ошибка: не указано имя файла (используй флаг -n)");
            return;
        }

        FileType fileType = getFileType(typeStr);
        if (fileType == null) {
            System.out.println("Ошибка: неизвестный тип файла '" + typeStr + "'");
            return;
        }

        try {
            Main.fs.writeFile(name, fileType, value.trim());
        } catch (Exception e) {
            System.out.println("Ошибка при создании файла: " + e.getMessage());
        }
    }

    // Метод выбора класса FileType по названию из флага -t
    private FileType getFileType(String typeStr) {
        return switch (typeStr) {
            case "txt", "text", ".txt" -> new Text();
            // Сюда потом легко добавишь новые типы, например:
            // case "json", ".json" -> new JsonFile();
            default -> null;
        };
    }
}
