public class Locker {
    private int number;
    private int size;
    private Student owner;

    public Locker(int number, int size) {
        if (number < 1) {
            throw new IllegalArgumentException("a locker number must be positive");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("a locker size must be 1-100");
        }
        this.number = number;
        this.size = size;
        this.owner = null;
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public Student getOwner() {
        return owner;
    }

    public boolean isFree() {
        return owner == null;
    }

    public boolean canFit(Student student) {
        return student != null && isFree() && student.getBagSize() <= size;
    }

    public void put(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student cannot be null");
        }
        if (!isFree()) {
            throw new IllegalStateException("locker " + number + " is already occupied");
        }
        if (student.getBagSize() > size) {
            throw new IllegalArgumentException("bag does not fit in locker " + number);
        }
        this.owner = student;
    }

    public Student take() {
        if (isFree()) {
            throw new IllegalStateException("locker " + number + " is already free");
        }
        Student previous = owner;
        owner = null;
        return previous;
    }

    public int getEmptySpace() {
        if (isFree()) {
            return size;
        }
        return size - owner.getBagSize();
    }

    public String toReportString() {
        if (isFree()) {
            return toString();
        }
        return toString() + ", empty " + getEmptySpace() + " l";
    }

    @Override
    public String toString() {
        String prefix = "Locker " + number + " (" + size + " l): ";
        if (isFree()) {
            return prefix + "free";
        }
        return prefix + owner.getName() + ", bag " + owner.getBagSize() + " l";
    }
}
