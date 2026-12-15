package org.library.FileTypes;

import java.util.List;

public interface FileType {
    String formatFile();
    List<Class<?>> typesFile();
    void synt();

    default String serialize(Object data) {
        return String.valueOf(data);
    }
}
