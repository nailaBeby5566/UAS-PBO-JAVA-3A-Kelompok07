package model;

public enum MetodeBayar {
    TUNAI("Tunai"),
    QRIS("QRIS");

    private final String label;

    MetodeBayar(String label){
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
 