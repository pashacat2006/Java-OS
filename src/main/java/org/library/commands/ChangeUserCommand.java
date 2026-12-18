package org.library.commands;

import org.library.FileTypes.Text;
import org.library.Main;
import org.library.Permissions;
import org.library.Systems.Security;

import java.util.Locale;

public class ChangeUserCommand extends Security implements Command{
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "cu";
    }

    @Override
    public String getLore() {
        return "Change user flags -r reg -p password -n name";
    }

    @Override
    public void action(String[] args) {
        if (args.length == 0) {
            System.out.println("Ошибка в синтаксесе");
            return;
        }
        String currentFlag = "";
        String username = "";
        String password = "";
        boolean reg = false;

        for (String arg : args) {
            if (arg.startsWith("-")) {
                currentFlag = arg.toLowerCase(Locale.ROOT);
                if (currentFlag.equals("-r") || currentFlag.equals("-reg")) {
                    reg = true;
                }
            } else {
                if (currentFlag.equals("-r") || currentFlag.equals("-reg")) {
                    reg = Boolean.parseBoolean(arg.trim());
                } else if (currentFlag.equals("-p") || currentFlag.equals("-password")) {
                    password += arg + " ";
                } else if (currentFlag.equals("-n") || currentFlag.equals("-name")) {
                    username += arg + " ";
                }
            }
        }

        username = username.trim();
        password = password.trim();


        if (username.equals("") && password.equals("")) {
            return;
        }

        if (reg) {
            createSF(new String[]{username},new String[]{password},new Text());
            if (username.equals("admin")) {
                Main.user_permission = Permissions.ADMIN;
            } else {
                Main.user_permission = Permissions.USER;
            }
        } else {
            if (checkPassword(username,password,new Text())) {
                if (username.equals("admin")) {
                    Main.user_permission = Permissions.ADMIN;
                } else {
                    Main.user_permission = Permissions.USER;
                }
            } else {
                System.out.println("Нету такого акаунта");
                return;
            }
        }
    }
}
