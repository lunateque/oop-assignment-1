import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LockerRoom room = readLockerRoom(scanner);
        if (room == null) {
            return;
        }

        System.out.println(room.formatStatus());
        runCommandLoop(scanner, room);
    }

    private static LockerRoom readLockerRoom(Scanner scanner) {
        while (true) {
            String countLine = readNextNonEmptyLine(scanner);
            if (countLine == null) {
                return null;
            }
            try {
                int count = Integer.parseInt(countLine);
                LockerRoom room = new LockerRoom(count);

                String sizesLine = readNextNonEmptyLine(scanner);
                if (sizesLine == null) {
                    System.out.println("Error: missing locker sizes");
                    return null;
                }
                String[] tokens = sizesLine.split("\\s+");
                if (tokens.length != count) {
                    System.out.println("Error: expected " + count + " locker sizes");
                    continue;
                }
                for (int i = 0; i < count; i++) {
                    int size = Integer.parseInt(tokens[i]);
                    room.addLocker(size);
                }
                return room;
            } catch (NumberFormatException e) {
                System.out.println("Error: invalid number");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static String readNextNonEmptyLine(Scanner scanner) {
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
        }
        return null;
    }

    private static void runCommandLoop(Scanner scanner, LockerRoom room) {
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] words = line.split("\\s+");
            String command = words[0];

            if (command.equals("exit")) {
                if (words.length != 1) {
                    System.out.println("Error: usage: exit");
                    continue;
                }
                break;
            }
            try {
                handleCommand(room, words);
            } catch (NumberFormatException e) {
                System.out.println("Error: invalid number");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void handleCommand(LockerRoom room, String[] words) {
        String command = words[0];
        switch (command) {
            case "put":
                if (words.length != 3) {
                    System.out.println("Error: usage: put <name> <bagSize>");
                    return;
                }
                int bagSize = Integer.parseInt(words[2]);
                Student student = new Student(words[1], bagSize);
                Locker assigned = room.put(student);
                System.out.println(student.getName() + " -> locker "
                        + assigned.getNumber() + " (" + assigned.getSize() + " l)");
                break;
            case "take":
                if (words.length != 2) {
                    System.out.println("Error: usage: take <name>");
                    return;
                }
                Locker freed = room.take(words[1]);
                System.out.println(words[1] + " took the bag from locker " + freed.getNumber());
                break;
            case "where":
                if (words.length != 2) {
                    System.out.println("Error: usage: where <name>");
                    return;
                }
                Locker found = room.findLocker(words[1]);
                System.out.println(found.getOwner().getName() + ": locker " + found.getNumber());
                break;
            case "status":
                if (words.length != 1) {
                    System.out.println("Error: usage: status");
                    return;
                }
                System.out.println(room.formatStatus());
                break;
            case "report":
                if (words.length != 1) {
                    System.out.println("Error: usage: report");
                    return;
                }
                System.out.println(room.formatReport());
                break;
            default:
                System.out.println("Error: unknown command: " + command);
                break;
        }
    }
}
