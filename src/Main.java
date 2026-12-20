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
        if (!scanner.hasNextLine()) {
            return null;
        }
        try {
            int count = Integer.parseInt(scanner.nextLine().trim());
            LockerRoom room = new LockerRoom(count);

            if (!scanner.hasNextLine()) {
                System.out.println("Error: missing locker sizes");
                return null;
            }
            String[] tokens = scanner.nextLine().trim().split(" ");
            if (tokens.length != count) {
                System.out.println("Error: expected " + count + " locker sizes");
                return null;
            }
            for (int i = 0; i < count; i++) {
                int size = Integer.parseInt(tokens[i]);
                room.addLocker(size);
            }
            return room;
        } catch (NumberFormatException e) {
            System.out.println("Error: invalid number");
            return null;
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    private static void runCommandLoop(Scanner scanner, LockerRoom room) {
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] words = line.split(" ");
            String command = words[0];

            if (command.equals("exit")) {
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
                if (words.length < 3) {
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
                if (words.length < 2) {
                    System.out.println("Error: usage: take <name>");
                    return;
                }
                Locker freed = room.take(words[1]);
                System.out.println(words[1] + " took the bag from locker " + freed.getNumber());
                break;
            case "where":
                if (words.length < 2) {
                    System.out.println("Error: usage: where <name>");
                    return;
                }
                Locker found = room.findLocker(words[1]);
                System.out.println(found.getOwner().getName() + ": locker " + found.getNumber());
                break;
            case "status":
                System.out.println(room.formatStatus());
                break;
            case "report":
                System.out.println(room.formatReport());
                break;
            default:
                System.out.println("Error: unknown command: " + command);
                break;
        }
    }
}
