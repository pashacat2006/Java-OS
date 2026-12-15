package org.library;

import org.library.FileTypes.Text;
import org.library.Systems.FileSystem;
import org.library.commands.*;
import org.library.commands.FileCommands.*;

import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.NoSuchFileException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public final static Map<String, Command> commands = new LinkedHashMap<>();
    public final static FileSystem fs = new FileSystem("JavaOs_Disk");

    public static void paint_logo() {
        String orange = "\u001B[38;5;208m";
        String blue = "\u001B[34m";
        String reset = "\u001B[0m";

        System.out.println(orange + "    ( (        " + orange + "_                  " + blue + "___  ____  ");
        System.out.println(orange + "     ) )      " + orange + "| | __ ___   ____ _" + blue + "/ _ \\/ ___| ");
        System.out.println(blue   + "  ........    " + orange + "| |/ _` \\ \\ / / _` " + blue + "| | | \\___ \\ ");
        System.out.println(blue   + "  |      |]   " + orange + "| | (_| |\\ V / (_| " + blue + "| |_| |___) |");
        System.out.println(blue   + "  \\      /   " + orange + "_/ |\\__,_| \\_/ \\__,_|" + blue + "\\___/|____/ ");
        System.out.println(blue   + "   `----'   " + orange + "|__/                              " + reset + "\n");
    }
    static String[] splitCommand(String line) {
        var parts = new ArrayList<String>();
        var word = new StringBuilder();
        boolean quoted = false;
        boolean started = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                quoted = !quoted;
                started = true;
            } else if (quoted && ch == '\\' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                word.append('"');
                i++;
            } else if (!quoted && Character.isWhitespace(ch)) {
                if (started) parts.add(word.toString());
                word.setLength(0);
                started = false;
            } else {
                word.append(ch);
                started = true;
            }
        }
        if (quoted) return null;
        if (started) parts.add(word.toString());
        return parts.toArray(String[]::new);
    }

    public static void terminal(Scanner sc, Map<String, Command> comandMap, Permissions perm) {
        while (true) {
            System.out.print("JavaOs" + fs.getPromptPath() + "> ");
            if (!sc.hasNextLine()) break;
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            String[] parts = splitCommand(input);
            if (parts == null) {
                System.out.println("Закройте двойные кавычки");
                continue;
            }
            String cmdName = parts[0].toLowerCase(Locale.ROOT);

            if (cmdName.equals("stop")) {
                System.out.println("Завершение работы JavaOS...");
                break;
            }

            Command cmd = comandMap.get(cmdName);
            if (cmd == null) {
                System.out.println("Команда не найдена");
            } else if (perm.ordinal() >= cmd.getPermission().ordinal()) {
                String[] args = java.util.Arrays.copyOfRange(parts, 1, parts.length);
                execute(cmd, args);
            } else {
                System.out.println("У вас недостаточно прав! Нужен уровень: " + cmd.getPermission());
            }
        }
    }
    static void execute(Command cmd, String[] args) {
        try {
            cmd.action(args);
        } catch (DirectoryNotEmptyException e) {
            System.out.println("Папка не пуста. Для удаления с содержимым используйте rm -n <путь> -r");
        } catch (FileAlreadyExistsException e) {
            System.out.println("Такой файл или папка уже существует");
        } catch (NoSuchFileException e) {
            System.out.println("Файл или папка не найдены");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
            System.out.println(cmd.getName() + " " + cmd.getLore());
        } catch (IOException | SecurityException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    static void registerFileCommands(Map<String, Command> commands, FileSystem fs) {
        addCommand(commands, new PrintPathCommand(fs));
        addCommand(commands, new ListFilesCommand(fs));
        addCommand(commands, new ChangeDirCommand(fs));
        addCommand(commands, new CreateDirCommand(fs));
        addCommand(commands, new CreateFileCommand(fs));
        addCommand(commands, new ReadFileCommand(fs));
        addCommand(commands, new EditFileCommand(fs));
        addCommand(commands, new AppendFileCommand(fs));
        addCommand(commands, new CopyFileCommand(fs));
        addCommand(commands, new MoveCommand(fs));
        addCommand(commands, new RemoveCommand(fs));
        commands.put("mkdir", commands.get("mdir"));
    }

    private static void addCommand(Map<String, Command> map, Command cmd) {
        map.put(cmd.getName().toLowerCase(Locale.ROOT), cmd);
    }
    public static void main(String[] args) {
        paint_logo();
        Scanner input = new Scanner(System.in);
        Permissions user_permission = Permissions.GUEST;

        addCommand(commands,new PrintCommand());
        addCommand(commands,new IconCommand());
        addCommand(commands,new HelpCommand());
        registerFileCommands(commands, fs);

        fs.registerFileType(new Text());

        terminal(input,commands,user_permission);
    }
}