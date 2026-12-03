package model;

public enum KategoriMinuman {
    COFFEE("Coffee"),
    NON_COFFEE("Non Coffee");

    private final String label;

    KategoriMinuman(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
