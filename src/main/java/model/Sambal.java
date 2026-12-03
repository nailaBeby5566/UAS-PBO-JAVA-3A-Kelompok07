package model;

//Pilihan saus untuk menu makanan.
public enum Sambal {
    IJO("Ijo"),
    MATAH("Matah"),
    MERAH("Merah"),
    BAWANG("Bawang");

    private final String label;

    Sambal(String label){
        this.label = label;
    }
    
    public String getLabel(){
        return label;
    }

    @Override 
    public String toString(){
        return label;
    }
}