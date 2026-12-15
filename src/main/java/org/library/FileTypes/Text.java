package org.library.FileTypes;

import java.util.List;

public class Text implements FileType {
    @Override
    public String formatFile() {
        return ".txt";
    }

    @Override
    public List<Class<?>> typesFile() {
        return List.of(String.class);
    }

    @Override
    public void synt() {

    }
}
