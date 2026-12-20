public class LockerRoom {
    private Locker[] lockers;
    private int count;

    public LockerRoom(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("locker room capacity must be positive");
        }
        this.lockers = new Locker[capacity];
        this.count = 0;
    }

    public int getCount() {
        return count;
    }

    public int getCapacity() {
        return lockers.length;
    }

    public Locker getLocker(int index) {
        if (index < 0 || index >= count) {
            throw new IllegalArgumentException("invalid locker index");
        }
        return lockers[index];
    }

    public Locker addLocker(int size) {
        if (count >= lockers.length) {
            throw new IllegalStateException("locker room is full (capacity " + lockers.length + ")");
        }
        Locker locker = new Locker(count + 1, size);
        lockers[count] = locker;
        count++;
        return locker;
    }

    public Locker put(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student cannot be null");
        }
        if (findByOwner(student.getName()) != null) {
            throw new IllegalStateException(student.getName() + " already has a locker");
        }

        Locker best = null;
        for (int i = 0; i < count; i++) {
            Locker candidate = lockers[i];
            if (!candidate.canFit(student)) {
                continue;
            }
            if (best == null
                    || candidate.getSize() < best.getSize()
                    || (candidate.getSize() == best.getSize()
                        && candidate.getNumber() < best.getNumber())) {
                best = candidate;
            }
        }

        if (best == null) {
            throw new IllegalStateException("no free locker for " + student.getName());
        }
        best.put(student);
        return best;
    }

    public Locker take(String name) {
        Locker locker = findLocker(name);
        locker.take();
        return locker;
    }

    public Locker findLocker(String name) {
        String cleanName = normalizeName(name);
        Locker locker = findByOwner(cleanName);
        if (locker == null) {
            throw new IllegalArgumentException(cleanName + " has no locker");
        }
        return locker;
    }

    public int getOccupiedCount() {
        int occupied = 0;
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                occupied++;
            }
        }
        return occupied;
    }

    public int getFreeVolume() {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (lockers[i].isFree()) {
                total += lockers[i].getSize();
            }
        }
        return total;
    }

    public int getOccupiedVolume() {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                total += lockers[i].getSize();
            }
        }
        return total;
    }

    public int getTotalBagVolume() {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                total += lockers[i].getOwner().getBagSize();
            }
        }
        return total;
    }

    public int getOccupiedEmptyVolume() {
        int total = 0;
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                total += lockers[i].getEmptySpace();
            }
        }
        return total;
    }

    public String formatStatus() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(lockers[i].toString());
        }
        return sb.toString();
    }

    public String formatReport() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(lockers[i].toReportString()).append('\n');
        }
        sb.append("Occupied lockers: ").append(getOccupiedCount()).append(" of ").append(count).append('\n');
        sb.append("Free volume: ").append(getFreeVolume()).append(" l\n");
        sb.append("Occupied volume: ").append(getOccupiedVolume())
                .append(" l (bags ").append(getTotalBagVolume())
                .append(" l, empty ").append(getOccupiedEmptyVolume()).append(" l)");
        return sb.toString();
    }

    private String normalizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("student name cannot be empty");
        }
        return name.trim();
    }

    private Locker findByOwner(String name) {
        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            if (!locker.isFree() && locker.getOwner().getName().equals(name)) {
                return locker;
            }
        }
        return null;
    }
}
