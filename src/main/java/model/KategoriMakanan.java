package model;

public enum KategoriMakanan {
    NASI("Nasi"),
    SNACK("Snack"),
    PASTRY("Pastry"),
    DESSERT("Dessert");

    private final String label;

    KategoriMakanan(String label) {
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
