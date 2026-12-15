package org.library.commands;

import org.library.FileTypes.Text;
import org.library.Permissions;
import org.library.Systems.FileSystem;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class FileCommands {
    private FileCommands() {}

    @FunctionalInterface
    private interface Operation {
        void run(List<String> args) throws IOException;
    }

    private record FileCommand(String getName, String getLore, Operation operation) implements Command {
        @Override
        public Permissions getPermission() {
            return Permissions.GUEST;
        }

        @Override
        public void action(String[] args) {
            try {
                operation.run(Arrays.asList(args));
            } catch (DirectoryNotEmptyException e) {
                System.out.println("Папка не пуста. Для удаления со всем содержимым используйте rm -r <путь>");
            } catch (FileAlreadyExistsException e) {
                System.out.println("Такой файл или папка уже существует");
            } catch (NoSuchFileException e) {
                System.out.println("Файл или папка не найдены");
            } catch (IOException | IllegalArgumentException | SecurityException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    public static void register(Map<String, Command> commands, FileSystem fs) {
        List<FileCommand> files = List.of(
            new FileCommand("pwd", "показать текущий путь", a -> {
                count(a, 0);
                System.out.println(fs.getPromptPath());
            }),
            new FileCommand("ls", "показать файлы и папки", a -> {
                count(a, 0);
                fs.listFiles();
            }),
            new FileCommand("cd", "[путь] — перейти в папку, .. — вверх, / — в корень",
                    a -> fs.changeDir(a.isEmpty() ? "/" : path(a))),
            new FileCommand("mdir", "[-n] <путь> — создать папку", a -> fs.createDir(path(a))),
            new FileCommand("cfile", "-n <имя> [-t txt] [-v текст] — создать файл .txt",
                    a -> create(fs, a)),
            new FileCommand("cat", "<путь> — прочитать файл", a -> fs.readFile(path(a))),
            new FileCommand("edit", "<путь> <текст> — заменить содержимое",
                    a -> edit(fs, a, false)),
            new FileCommand("append", "<путь> <текст> — добавить строку",
                    a -> edit(fs, a, true)),
            new FileCommand("cp", "<файл> <новый путь> — скопировать файл", a -> {
                count(a, 2);
                fs.copyFile(a.get(0), a.get(1));
            }),
            new FileCommand("mv", "<путь> <новый путь> — переместить или переименовать", a -> {
                count(a, 2);
                fs.move(a.get(0), a.get(1));
            }),
            new FileCommand("rm", "[-r] <путь> — удалить, с -r также всё содержимое папки", a -> {
                boolean recursive = !a.isEmpty() && a.getFirst().equals("-r");
                fs.delete(path(recursive ? a.subList(1, a.size()) : a), recursive);
            })
        );
        for (FileCommand command : files) commands.put(command.getName(), command);
        commands.put("mkdir", commands.get("mdir"));
    }

    private static void count(List<String> args, int expected) {
        if (args.size() != expected) throw new IllegalArgumentException("Проверьте аргументы команды (help)");
    }

    private static String path(List<String> args) {
        if (!args.isEmpty() && Set.of("-n", "-name").contains(args.getFirst().toLowerCase(Locale.ROOT))) {
            return String.join(" ", args.subList(1, args.size()));
        }
        count(args, 1);
        return args.getFirst();
    }

    private static void edit(FileSystem fs, List<String> args, boolean append) throws IOException {
        if (!args.isEmpty() && (args.getFirst().equals("-n") || args.getFirst().equals("-name"))) {
            if (args.size() < 4 || !Set.of("-v", "-value").contains(args.get(2))) {
                throw new IllegalArgumentException("Используйте -n <путь> -v <текст>");
            }
            args = new ArrayList<>(args);
            args.remove(2);
            args.remove(0);
        }
        if (args.size() < 2) throw new IllegalArgumentException("Укажите путь и текст");
        String name = args.getFirst();
        String value = String.join(" ", args.subList(1, args.size()));
        if (append) fs.appendFile(name, value);
        else fs.editFile(name, value, false);
    }

    private static void create(FileSystem fs, List<String> args) throws IOException {
        Map<String, String> fields = new HashMap<>();
        String key = "name";
        for (String arg : args) {
            String flag = switch (arg.toLowerCase(Locale.ROOT)) {
                case "-n", "-name" -> "name";
                case "-v", "-value" -> "value";
                case "-t", "-type" -> "type";
                default -> null;
            };
            if (flag != null) {
                key = flag;
            } else {
                fields.merge(key, arg, (left, right) -> left + " " + right);
            }
        }
        String name = fields.getOrDefault("name", "");
        if (name.isBlank()) throw new IllegalArgumentException("Укажите имя файла");
        String type = fields.getOrDefault("type", "txt").toLowerCase(Locale.ROOT);
        if (!Set.of("txt", ".txt", "text").contains(type)) {
            throw new IllegalArgumentException("Неизвестный тип файла " + type);
        }
        fs.writeFile(name, new Text(), fields.getOrDefault("value", ""));
    }
}
