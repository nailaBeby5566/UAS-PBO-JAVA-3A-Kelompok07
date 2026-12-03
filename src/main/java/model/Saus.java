package model;

//Pilihan saus untuk menu makanan.
public enum Saus {
    BLACK_PEPPER("Black Pepper"),
    BBQ("BBQ"),
    GOCHUJANG("Gochujang"),
    MENTAI("Mentai"),
    CURRY("Curry");

    private final String label;

    Saus(String label) {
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
