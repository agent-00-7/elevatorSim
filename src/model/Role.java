package model;

public enum Role {
    REPAIRMAN(0),
    STUDENT(1),
    PORTER(2),
    PROFESSOR(3),
    ACADEMIC_VP(4);

    private final int rank;
    Role(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }

}
