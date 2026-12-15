package org.library.commands;

import org.library.Main;
import org.library.Permissions;

public class HelpCommand implements Command{
    @Override
    public Permissions getPermission() {
        return Permissions.GUEST;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getLore() {
        return "показать все команды и их описания";
    }

    @Override
    public void action(String[] args) {
        for (String command : Main.commands.keySet()) {
            String lore = Main.commands.get(command).getLore();
            System.out.println(command + (lore.startsWith("-") ? " " : " — ") + lore);
        }
        System.out.println("stop — завершить работу JavaOS");
    }
}
