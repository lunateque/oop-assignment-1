import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class TestRunner {
    private static int total = 0;
    private static int passed = 0;

    public static void main(String[] args) {
        System.out.printf("%-3s | %-8s | %-34s | %-40s | %-40s | %-4s%n",
                "#", "Type", "Input", "Expected", "Actual", "Res");
        System.out.println("-".repeat(142));

        testBestFitAllocation();
        testEqualSizeTieBreak();
        testTakeAndReuseLocker();
        testFindAndReport();
        testExactFitZeroEmpty();
        testMinValidBounds();
        testMaxValidBounds();
        testNameTrimAndSetBagSize();
        testDaySimulation230789();
        testDaySimulation260974();
        testInvalidLockerSize();
        testInvalidBagSize();
        testBlankStudentName();
        testDuplicateStudentRefused();
        testNoFreeFittingLocker();
        testTakeMissingStudent();
        testRoomCapacityExceeded();

        System.out.println("-".repeat(142));
        System.out.println("Summary: " + passed + "/" + total + " tests passed");
        if (passed != total) {
            System.exit(1);
        }
    }

    private static LockerRoom createStandardRoom() {
        int[] sizes = {10, 20, 20, 30, 50, 80};
        LockerRoom room = new LockerRoom(sizes.length);
        for (int size : sizes) {
            room.addLocker(size);
        }
        return room;
    }

    private static void check(String type, String input, String expected, String actual) {
        total++;
        boolean ok = expected.equals(actual);
        if (ok) {
            passed++;
        }
        System.out.printf("%-3d | %-8s | %-34s | %-40s | %-40s | %-4s%n",
                total, type, input, expected, actual, ok ? "PASS" : "FAIL");
    }

    private static void testBestFitAllocation() {
        LockerRoom room = createStandardRoom();
        Locker assigned = room.put(new Student("Aliya", 15));
        String actual = "locker " + assigned.getNumber() + " (" + assigned.getSize() + " l)";
        check("Normal", "put Aliya 15", "locker 2 (20 l)", actual);
    }

    private static void testEqualSizeTieBreak() {
        LockerRoom room = createStandardRoom();
        Locker first = room.put(new Student("Aliya", 15));
        Locker second = room.put(new Student("Erlan", 18));
        String actual = "Aliya->" + first.getNumber() + ", Erlan->" + second.getNumber();
        check("Normal", "put Aliya 15; put Erlan 18", "Aliya->2, Erlan->3", actual);
    }

    private static void testTakeAndReuseLocker() {
        LockerRoom room = createStandardRoom();
        room.put(new Student("Aliya", 15));
        room.put(new Student("Erlan", 18));
        Locker freed = room.take("Aliya");
        Locker reused = room.put(new Student("Dana", 15));
        String actual = "freed " + freed.getNumber() + ", reused " + reused.getNumber();
        check("Normal", "take Aliya; put Dana 15", "freed 2, reused 2", actual);
    }

    private static void testFindAndReport() {
        LockerRoom room = createStandardRoom();
        room.put(new Student("Aliya", 15));
        room.put(new Student("Dias", 25));
        room.put(new Student("Erlan", 18));
        Locker found = room.findLocker("Dias");
        String actual = "L" + found.getNumber() + "; " + room.getOccupiedCount() + "/6, free "
                + room.getFreeVolume() + ", occ " + room.getOccupiedVolume()
                + " (" + room.getTotalBagVolume() + "/" + room.getOccupiedEmptyVolume() + ")";
        check("Normal", "where Dias; report (Task 3)", "L4; 3/6, free 140, occ 70 (58/12)", actual);
    }

    private static void testExactFitZeroEmpty() {
        LockerRoom room = createStandardRoom();
        Locker assigned = room.put(new Student("Aliya", 20));
        String actual = "locker " + assigned.getNumber() + ", empty " + assigned.getEmptySpace() + " l";
        check("Edge", "put Aliya 20 (exact fit)", "locker 2, empty 0 l", actual);
    }

    private static void testMinValidBounds() {
        LockerRoom room = new LockerRoom(1);
        room.addLocker(1);
        Locker assigned = room.put(new Student("Min", 1));
        String actual = "locker " + assigned.getNumber() + " (" + assigned.getSize()
                + " l), empty " + assigned.getEmptySpace() + " l";
        check("Edge", "Locker(1,1) + bag 1 l", "locker 1 (1 l), empty 0 l", actual);
    }

    private static void testMaxValidBounds() {
        LockerRoom room = new LockerRoom(1);
        room.addLocker(100);
        Locker assigned = room.put(new Student("Max", 100));
        String actual = "locker " + assigned.getNumber() + " (" + assigned.getSize()
                + " l), empty " + assigned.getEmptySpace() + " l";
        check("Edge", "Locker(1,100) + bag 100 l", "locker 1 (100 l), empty 0 l", actual);
    }

    private static void testNameTrimAndSetBagSize() {
        LockerRoom room = createStandardRoom();
        Student student = new Student("  Aliya  ", 10);
        student.setBagSize(25);
        Locker assigned = room.put(student);
        Locker found = room.findLocker(" Aliya ");
        String actual = found.getOwner().getName() + "->L" + assigned.getNumber()
                + " (bag " + found.getOwner().getBagSize() + " l)";
        check("Edge", "trim name + setBagSize(25)", "Aliya->L4 (bag 25 l)", actual);
    }

    private static void testDaySimulation230789() {
        LockerRoom room = runQuietDaySimulation("230789");
        String actual = room.getOccupiedCount() + "/6, free " + room.getFreeVolume()
                + ", occ " + room.getOccupiedVolume()
                + " (" + room.getTotalBagVolume() + "/" + room.getOccupiedEmptyVolume() + ")";
        check("Edge", "day 230789 (Task 4 example)", "5/6, free 30, occ 180 (115/65)", actual);
    }

    private static void testDaySimulation260974() {
        LockerRoom room = runQuietDaySimulation("260974");
        String actual = room.getOccupiedCount() + "/6, free " + room.getFreeVolume()
                + ", occ " + room.getOccupiedVolume()
                + " (" + room.getTotalBagVolume() + "/" + room.getOccupiedEmptyVolume() + ")";
        check("Edge", "day 260974 (own barcode)", "6/6, free 0, occ 210 (150/60)", actual);
    }

    private static LockerRoom runQuietDaySimulation(String barcode) {
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()));
            return Main.runDaySimulation(barcode);
        } finally {
            System.setOut(original);
        }
    }

    private static void testInvalidLockerSize() {
        LockerRoom room = new LockerRoom(3);
        String actual = "no error";
        try {
            room.addLocker(0);
        } catch (IllegalArgumentException e) {
            actual = "Error: " + e.getMessage();
        }
        check("Invalid", "addLocker(0)", "Error: a locker size must be 1-100", actual);
    }

    private static void testInvalidBagSize() {
        String actual = "no error";
        try {
            new Student("Erlan", 120);
        } catch (IllegalArgumentException e) {
            actual = "Error: " + e.getMessage();
        }
        check("Invalid", "put Erlan 120", "Error: a bag must have 1-100 l", actual);
    }

    private static void testBlankStudentName() {
        String actual = "no error";
        try {
            new Student("   ", 10);
        } catch (IllegalArgumentException e) {
            actual = "Error: " + e.getMessage();
        }
        check("Invalid", "Student(\"   \", 10)", "Error: student name cannot be empty", actual);
    }

    private static void testDuplicateStudentRefused() {
        LockerRoom room = createStandardRoom();
        room.put(new Student("Aliya", 15));
        String actual = "no error";
        try {
            room.put(new Student("Aliya", 5));
        } catch (IllegalStateException e) {
            actual = "Error: " + e.getMessage();
        }
        check("Invalid", "put Aliya 5 (already has L2)", "Error: Aliya already has a locker", actual);
    }

    private static void testNoFreeFittingLocker() {
        LockerRoom room = createStandardRoom();
        String actual = "no error";
        try {
            room.put(new Student("Timur", 90));
        } catch (IllegalStateException e) {
            actual = "Error: " + e.getMessage();
        }
        check("Invalid", "put Timur 90 (max locker 80)", "Error: no free locker for Timur", actual);
    }

    private static void testTakeMissingStudent() {
        LockerRoom room = createStandardRoom();
        String actual = "no error";
        try {
            room.take("Bob");
        } catch (IllegalArgumentException e) {
            actual = "Error: " + e.getMessage();
        }
        check("Invalid", "take Bob (no locker)", "Error: Bob has no locker", actual);
    }

    private static void testRoomCapacityExceeded() {
        LockerRoom room = new LockerRoom(1);
        room.addLocker(20);
        String actual = "no error";
        try {
            room.addLocker(30);
        } catch (IllegalStateException e) {
            actual = "Error: " + e.getMessage();
        }
        check("Invalid", "addLocker past capacity 1", "Error: locker room is full (capacity 1)", actual);
    }
}
