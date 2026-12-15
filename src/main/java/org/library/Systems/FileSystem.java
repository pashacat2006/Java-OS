package org.library.Systems;

import org.library.FileTypes.FileType;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import java.nio.file.attribute.BasicFileAttributes;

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

    private Path resolveSafe(String name) throws IOException {
        if (name.isBlank()) throw new IllegalArgumentException("Укажите путь");
        String path = name.replace('\\', '/');
        Path base = currentDir;
        if (path.equals("~") || path.startsWith("~/") || path.startsWith("/")) {
            base = rootDir;
            path = path.equals("~") ? "" : path.substring(path.indexOf('/') + 1);
        }
        Path relative = Path.of(path);
        Path target = base.resolve(relative).normalize();
        if (relative.getRoot() != null || !target.startsWith(rootDir)) {
            throw new SecurityException("Выход за пределы диска JavaOS запрещён");
        }
        Path realRoot = rootDir.toRealPath();
        Path cursor = rootDir;
        for (Path part : rootDir.relativize(target)) {
            cursor = cursor.resolve(part);
            if (Files.isSymbolicLink(cursor)
                    || (Files.exists(cursor) && !cursor.toRealPath().startsWith(realRoot))) {
                throw new SecurityException("Переход по ссылке за пределы диска запрещён");
            }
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

    public void writeFile(String name, FileType type, Object data, boolean overwrite) throws IOException {
        boolean isAllowed = type.typesFile().stream().anyMatch(c -> c.isInstance(data));
        if (!isAllowed) {
            System.out.println("Ошибка: формат " + type.formatFile() + " не поддерживает тип " + data.getClass().getSimpleName());
            return;
        }

        String fullName = name.toLowerCase(java.util.Locale.ROOT).endsWith(type.formatFile()) ? name : name + type.formatFile();
        Path target = resolveSafe(fullName);
        if (overwrite) {
            Files.writeString(target, type.serialize(data));
        } else {
            Files.writeString(target, type.serialize(data), StandardOpenOption.CREATE_NEW);
        }
        System.out.println("Файл сохранён: " + fullName);
    }

    public void appendFile(String name, Object data) throws IOException {
        Path target = resolveSafe(name);
        if (!Files.isRegularFile(target)) throw new NoSuchFileException(name);
        FileType type = detectType(name);
        if (type != null && type.typesFile().stream().noneMatch(c -> c.isInstance(data))) {
            throw new IllegalArgumentException("Неподдерживаемый тип данных");
        }
        String text = type == null ? String.valueOf(data) : type.serialize(data);
        if (Files.size(target) > 0) text = "\n" + text;
        Files.writeString(target, text, StandardOpenOption.APPEND);
        if (type != null) type.synt();
        System.out.println("Файл изменён: " + name);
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

    private Path movable(String name) throws IOException {
        Path target = resolveSafe(name);
        if (currentDir.startsWith(target) || currentDir.toRealPath().startsWith(target.toRealPath())) {
            throw new IllegalArgumentException("Нельзя удалить или переместить текущую папку или её родителя");
        }
        return target;
    }

    public void move(String from, String to) throws IOException {
        Path source = movable(from);
        Path destination = resolveSafe(to);
        Files.move(source, destination);
        boolean renamed = source.getParent().equals(destination.getParent());
        System.out.println((renamed ? "Переименовано: " : "Перемещено: ") + to);
    }

    public void copyFile(String from, String to) throws IOException {
        Path source = resolveSafe(from);
        if (!Files.isRegularFile(source)) throw new IllegalArgumentException("Укажите существующий файл");
        Files.copy(source, resolveSafe(to));
        System.out.println("Скопировано: " + to);
    }

    public void delete(String name, boolean recursive) throws IOException {
        Path target = movable(name);
        if (recursive && Files.isDirectory(target)) {
            Files.walkFileTree(target, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                    if (attrs.isOther() || !dir.toRealPath().startsWith(target.toRealPath())) {
                        throw new SecurityException("Удаление через ссылку запрещено");
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException error) throws IOException {
                    if (error != null) throw error;
                    Files.delete(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        } else {
            Files.delete(target);
        }
        System.out.println("Удалено: " + name);
    }

    public void listFiles() throws IOException {
        try (Stream<Path> stream = Files.list(currentDir)) {
            stream.sorted().forEach(p -> {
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

    public void changeDir(String name) throws IOException {
        Path target = resolveSafe(name);
        if (Files.exists(target) && Files.isDirectory(target)) {
            currentDir = target;
        } else {
            System.out.println("Папка не найдена: " + name);
        }
    }
}
