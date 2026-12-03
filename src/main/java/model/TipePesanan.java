package model;

public enum TipePesanan {

    DINE_IN("Dine In"),
    DINE_OUT("Dine Out");

    private final String label;

    TipePesanan(String label){
        this.label=label;
    }

    public String getLabel(){
        return label;
    }

    @Override 
    public String toString(){
        return label;
    }
}