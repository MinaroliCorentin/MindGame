package data;

public final class GenerateurID {

    private static GenerateurID instance ;
    private int value = 0 ;

    private GenerateurID(){
    }

    public static GenerateurID getInstance(){
        if ( instance == null){
            instance = new GenerateurID();
        }
        return instance ;
    }

    public int getNextID() {
        this.value++;
        return this.value;
    }

}
