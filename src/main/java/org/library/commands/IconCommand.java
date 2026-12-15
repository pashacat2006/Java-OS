package org.library.commands;

import org.library.Main;
import org.library.Permissions;

public class IconCommand implements Command{

    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "icon";
    }

    @Override
    public String getLore() {
        return "показать логотип JavaOS";
    }

    @Override
    public void action(String[] args) {
        Main.paint_logo();
    }
}
