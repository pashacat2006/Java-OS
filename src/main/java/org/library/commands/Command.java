package org.library.commands;

import org.library.Permissions;

import java.io.IOException;

public interface Command {
     default Permissions getPermission() {
        return Permissions.USER;
    }
     String getName();
     String getLore();
     void action(String[] args) throws IOException;
}
