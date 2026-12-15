package org.library.Systems;

import org.library.FileTypes.FileType;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public class FileSystem {
    private final Path rootDir;
    private Path currentDir;
    private final Map<String, FileType> fileTypes = new HashMap<>();

    public FileSystem(String rootFolderName) {
        this.rootDir = Paths.get(rootFolderName).toAbsolutePath().normalize();
        this.currentDir = this.rootDir;
        try {
            Files.createDirectories(rootDir);
        } catch (IOException e) {
            System.out.println("Ошибка инициализации диска: " + e.getMessage());
        }
    }

    public void registerFileType(FileType type) {
        fileTypes.put(type.formatFile().toLowerCase(), type);
    }

    private FileType detectType(String fileName) {
        for (Map.Entry<String, FileType> entry : fileTypes.entrySet()) {
            if (fileName.toLowerCase().endsWith(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private Path resolveSafe(String name) {
        Path target = currentDir.resolve(name).normalize();
        if (!target.startsWith(rootDir)) {
            throw new SecurityException("Доступ запрещён: выход за пределы диска JavaOS!");
        }
        return target;
    }

    public String getPromptPath() {
        Path relative = rootDir.relativize(currentDir);
        return relative.toString().isEmpty() ? "~" : "~/" + relative.toString().replace("\\", "/");
    }

    public void createDir(String name) throws IOException {
        Files.createDirectories(resolveSafe(name));
        System.out.println("Папка создана: " + name);
    }

    public void writeFile(String name, FileType type, Object data) throws IOException {
        boolean isAllowed = type.typesFile().stream().anyMatch(c -> c.isInstance(data));
        if (!isAllowed) {
            System.out.println("Ошибка: формат " + type.formatFile() + " не поддерживает тип " + data.getClass().getSimpleName());
            return;
        }

        String fullName = name.endsWith(type.formatFile()) ? name : name + type.formatFile();
        Files.writeString(resolveSafe(fullName), type.serialize(data));
        System.out.println("Файл сохранён: " + fullName);
    }

    public void appendFile(String name, Object data) throws IOException {
        Path target = resolveSafe(name);
        if (!Files.exists(target)) {
            System.out.println("Файл не найден: " + name);
            return;
        }

        FileType type = detectType(name);
        if (type != null) {
            boolean isAllowed = type.typesFile().stream().anyMatch(c -> c.isInstance(data));
            if (!isAllowed) {
                System.out.println("Ошибка: нельзя дописать " + data.getClass().getSimpleName() + " в " + type.formatFile());
                return;
            }
            Files.writeString(target, "\n" + type.serialize(data), StandardOpenOption.APPEND);
            type.synt(); // Проверяем синтаксис после изменения
        } else {
            Files.writeString(target, "\n" + data, StandardOpenOption.APPEND);
        }
        System.out.println("Данные добавлены в: " + name);
    }

    public void readFile(String name) throws IOException {
        Path target = resolveSafe(name);
        if (!Files.exists(target) || Files.isDirectory(target)) {
            System.out.println("Файл не найден: " + name);
            return;
        }

        FileType type = detectType(name);
        if (type != null) {
            type.synt();
        }

        System.out.println(Files.readString(target));
    }

    public void delete(String name) throws IOException {
        Path target = resolveSafe(name);
        if (target.equals(rootDir)) {
            System.out.println("Нельзя удалить корневой диск!");
            return;
        }
        if (!Files.exists(target)) {
            System.out.println("Объект не найден: " + name);
            return;
        }

        try (Stream<Path> walk = Files.walk(target)) {
            walk.sorted(java.util.Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        } catch (IOException e) {
                            System.out.println("Не удалось удалить: " + p.getFileName());
                        }
                    });
        }
        System.out.println("Удалено: " + name);
    }

    public void listFiles() throws IOException {
        try (Stream<Path> stream = Files.list(currentDir)) {
            stream.forEach(p -> {
                if (Files.isDirectory(p)) {
                    System.out.println("[DIR]  " + p.getFileName());
                } else {
                    FileType type = detectType(p.getFileName().toString());
                    String label = (type != null) ? "[" + type.getClass().getSimpleName().toUpperCase() + "] " : "[FILE] ";
                    System.out.println(label + p.getFileName());
                }
            });
        }
    }

    public void changeDir(String name) {
        Path target = resolveSafe(name);
        if (Files.exists(target) && Files.isDirectory(target)) {
            currentDir = target;
        } else {
            System.out.println("Папка не найдена: " + name);
        }
    }
}
