package org.library.commands;

import org.library.Main;
import org.library.Permissions;

import java.io.IOException;

public class CreateDirCommand implements Command {
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "mdir";
    }

    @Override
    public String getLore() {
        return "make a new dirictory flags -n name";
    }

    @Override
    public void action(String[] args) {
        String currentFlag = "";
        String name = "";
        for (String arg : args) {
            if (arg.startsWith("-")) {
                currentFlag = arg.toLowerCase();
            } else {
                if (currentFlag.equals("-n") || currentFlag.equals("-name")) {
                    name += arg + " ";
                }
            }
        }

        try {
            Main.fs.createDir(name.trim());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}