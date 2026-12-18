package org.library;

import org.library.FileTypes.Text;
import org.library.Systems.FileSystem;
import org.library.Systems.Security;
import org.library.commands.*;
import org.library.commands.FileCommands.*;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main extends Security {
    public final static Map<String, Command> commands = new LinkedHashMap<>();
    public final static FileSystem fs = new FileSystem("JavaOs_Disk");
    public static Permissions user_permission = Permissions.GUEST;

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

    public static void terminal(Scanner sc, Map<String, Command> comandMap, Permissions perm) {
        while (true) {
            System.out.print("JavaOs" + fs.getPromptPath() + "> ");
            if (!sc.hasNextLine()) break;
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            var words = new ArrayList<String>();
            var word = new StringBuilder();
            boolean quoted = false;
            boolean started = false;
            for (int i = 0; i < input.length(); i++) {
                char ch = input.charAt(i);
                if (ch == '"') {
                    quoted = !quoted;
                    started = true;
                } else if (quoted && ch == '\\' && i + 1 < input.length() && input.charAt(i + 1) == '"') {
                    word.append('"');
                    i++;
                } else if (!quoted && Character.isWhitespace(ch)) {
                    if (started) words.add(word.toString());
                    word.setLength(0);
                    started = false;
                } else {
                    word.append(ch);
                    started = true;
                }
            }
            if (quoted) {
                System.out.println("Закройте двойные кавычки");
                continue;
            }
            if (started) words.add(word.toString());
            if (words.isEmpty()) continue;
            String cmdName = words.getFirst().toLowerCase(Locale.ROOT);

            if (cmdName.equals("stop")) {
                System.out.println("Завершение работы JavaOS...");
                break;
            }

            Command cmd = comandMap.get(cmdName);
            if (cmd == null) {
                System.out.println("Команда не найдена");
            } else if (perm.ordinal() >= cmd.getPermission().ordinal()) {
                String[] args = words.subList(1, words.size()).toArray(String[]::new);
                cmd.action(args);
            } else {
                System.out.println("У вас недостаточно прав! Нужен уровень: " + cmd.getPermission());
            }
        }
    }

    private static void addCommand(Map<String, Command> map, Command cmd) {
        map.put(cmd.getName().toLowerCase(Locale.ROOT), cmd);
    }

    private static void initStorage() {
        try {
            SFS.createDir("~/PSD");
            SFS.writeFile("~/PSD/ps", new Text(), "", false);
        } catch (FileAlreadyExistsException ignored) {
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void registerCommands() {
        addCommand(commands, new PrintCommand());
        addCommand(commands, new IconCommand());
        addCommand(commands, new HelpCommand());
        addCommand(commands, new PrintPathCommand());
        addCommand(commands, new ListFilesCommand());
        addCommand(commands, new ChangeDirCommand());
        addCommand(commands, new CreateDirCommand());
        addCommand(commands, new CreateFileCommand());
        addCommand(commands, new ReadFileCommand());
        addCommand(commands, new AddFileCommand());
        addCommand(commands, new CopyFileCommand());
        addCommand(commands, new RenameCommand());
        addCommand(commands, new DeleteCommand());
        addCommand(commands,new ChangeUserCommand());
    }

    public static void main(String[] args) {
        paint_logo();
        Scanner input = new Scanner(System.in);

        initStorage();

        registerCommands();

        fs.registerFileType(new Text());

        terminal(input, commands, user_permission);
    }
}
