package org.library.commands;


import org.library.Permissions;

public class PrintCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "print";
    }

    @Override
    public String getLore() {
        return "-t <текст> [-u] [-r <число>] — вывести текст, -u — заглавными буквами, -r — число повторов";
    }

    @Override
    public void action(String[] args) {
        if (args.length == 0) {
            System.out.println("Test text");
            return;
        }

        String text = "";
        int repeat = 1;
        boolean upper = false;

        String currentFlag = "";

        for (String arg : args) {
            if (arg.startsWith("-")) {
                currentFlag = arg.toLowerCase();

                if (currentFlag.equals("-u") || currentFlag.equals("-upper")) {
                    upper = true;
                }
            } else {
                if (currentFlag.equals("-t") || currentFlag.equals("-text")) {
                    text += arg + " ";
                } else if (currentFlag.equals("-u") || currentFlag.equals("-upper")) {
                    upper = arg.trim().equalsIgnoreCase("true");
                } else if (currentFlag.equals("-r") || currentFlag.equals("-repeat")) {
                    try {
                        repeat = Integer.parseInt(arg.trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Ошибка: после -r нужно указать число!");
                        return;
                    }
                }
            }
        }

        String result = upper ? text.trim().toUpperCase() : text.trim();
        for (int i = 0; i < repeat; i++) {
            System.out.println(result);
        }
    }

}
