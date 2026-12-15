package org.library;

import org.library.FileTypes.Text;
import org.library.Systems.FileSystem;
import org.library.commands.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public final static Map<String, Command> commands = new HashMap<>();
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
    public static void terminal(Scanner sc, Map<String, Command> comandMap, Permissions perm) {
        while (true) {
            System.out.print("JavaOs~> ");
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+");
            String cmdName = parts[0].toLowerCase();

            if (cmdName.equals("stop")) {
                System.out.println("Завершение работы JavaOS...");
                break;
            }

            Command cmd = comandMap.get(cmdName);
            if (cmd == null) {
                System.out.println("Команда не найдена");
            } else if (perm.ordinal() >= cmd.getPermission().ordinal()) {
                String[] args = java.util.Arrays.copyOfRange(parts, 1, parts.length);
                cmd.action(args);
            } else {
                System.out.println("У вас недостаточно прав! Нужен уровень: " + cmd.getPermission());
            }
        }
    }
    private static void addCommand(Map<String, Command> map, Command cmd) {
        map.put(cmd.getName().toLowerCase(), cmd);
    }
    public static void main(String[] args) {
        paint_logo();
        Scanner input = new Scanner(System.in);
        Permissions user_permission = Permissions.GUEST;

        addCommand(commands,new PrintCommand());
        addCommand(commands,new IconCommand());
        addCommand(commands,new HelpCommand());
        addCommand(commands,new CreateDirCommand());
        addCommand(commands,new CreateFileCommand());

        fs.registerFileType(new Text());

        terminal(input,commands,user_permission);
    }
}