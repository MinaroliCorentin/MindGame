package data;

public final class GenerateurPartieID {

    private static GenerateurPartieID instance ;
    private int value = 0 ;

    private GenerateurPartieID(){
    }

    public static GenerateurPartieID getInstance(){
        if ( instance == null){
            instance = new GenerateurPartieID();
        }
        return instance ;
    }

    public String getNextID() {
        this.value++;
        return "Partie"+this.value;
    }

}
