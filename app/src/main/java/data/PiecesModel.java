package data;

import android.graphics.Bitmap;

public class PiecesModel {

    //
    private int id ;

    // Ligne ou la piece devrait être
    private int ligCorrecte ;
    // Colonne ou la piece devrait être
    private int colCorrecte;

    // Ligne actuelle de la piece
    private int ligActuelle ;
    // Colonne actuelle de la piece
    private int colActuelle;

    private Enum Rotation ;

    private Enum Forme ;

    private Bitmap Image ;


    public PiecesModel(){

    }

}
