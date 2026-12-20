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
            throw new IllegalStateException("locker room is full");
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
            if (!candidate.isFree() || candidate.getSize() < student.getBagSize()) {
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
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("student name cannot be empty");
        }
        Locker locker = findByOwner(name);
        if (locker == null) {
            throw new IllegalArgumentException(name + " has no locker");
        }
        locker.take();
        return locker;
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
