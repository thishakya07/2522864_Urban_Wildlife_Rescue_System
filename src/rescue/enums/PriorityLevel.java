package rescue.enums;

public enum PriorityLevel {
    CRITICAL(4), HIGH(3), MEDIUM(2), LOW(1);
    private final int rank;
    PriorityLevel(int rank) {
        this.rank = rank;
    }
    public int getRank() {
        return rank;
    }
}
