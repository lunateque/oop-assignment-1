import java.util.Scanner;

public class Main {
    private static final int[] DEFAULT_LOCKER_SIZES = {10, 20, 20, 30, 50, 80};

    public static void main(String[] args) {
        if (args.length == 2 && args[0].equals("--day")) {
            try {
                runDaySimulation(args[1]);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
            return;
        }
        if (args.length != 0) {
            System.out.println("Error: usage: java Main [--day <6-digit-barcode>]");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        LockerRoom room = readLockerRoom(scanner);
        if (room == null) {
            return;
        }

        System.out.println(room.formatStatus());
        runCommandLoop(scanner, room);
    }

    public static LockerRoom runDaySimulation(String barcode) {
        if (barcode == null || !barcode.matches("\\d{6}")) {
            throw new IllegalArgumentException("barcode must be 6 digits");
        }

        LockerRoom room = new LockerRoom(DEFAULT_LOCKER_SIZES.length);
        for (int size : DEFAULT_LOCKER_SIZES) {
            room.addLocker(size);
        }

        System.out.println("Day simulation for barcode " + barcode);
        for (int i = 0; i < 6; i++) {
            int digit = barcode.charAt(i) - '0';
            int bagSize = (digit + 1) * 5;
            executePut(room, "S" + (i + 1), bagSize);
        }

        executeTake(room, "S2");
        executeTake(room, "S5");

        executePut(room, "S7", 40);
        executePut(room, "S8", 15);

        System.out.println(room.formatReport());
        return room;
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
                executePut(room, words[1], Integer.parseInt(words[2]));
                break;
            case "take":
                if (words.length != 2) {
                    System.out.println("Error: usage: take <name>");
                    return;
                }
                executeTake(room, words[1]);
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
            case "day":
                if (words.length != 2) {
                    System.out.println("Error: usage: day <6-digit-barcode>");
                    return;
                }
                runDaySimulation(words[1]);
                break;
            default:
                System.out.println("Error: unknown command: " + command);
                break;
        }
    }

    private static void executePut(LockerRoom room, String name, int bagSize) {
        try {
            Student student = new Student(name, bagSize);
            Locker assigned = room.put(student);
            System.out.println(student.getName() + " -> locker "
                    + assigned.getNumber() + " (" + assigned.getSize() + " l)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void executeTake(LockerRoom room, String name) {
        try {
            Locker freed = room.take(name);
            System.out.println(name + " took the bag from locker " + freed.getNumber());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
