package data;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;

public class PuzzleModel {

    private String nom ;

    private Uri imagePath ;

    private Bitmap image ;

    private HashMap<Integer, Integer> dimensions ;


    // <ID, <LargueurActuel, LargueurBonne>>
    private HashMap<Integer, HashMap<Integer, Integer>> piecesBienPlacees ;
    // <ID, <ColActuel, ColBonne>>
    private HashMap<Integer, HashMap<Integer, Integer>> piecesMalPlacees ;


    public PuzzleModel(String nom, Intent data){

        this.nom = nom ;

        this.imagePath = data.getData();
        //this.image = MediaStore.Images.Media.getBitmap(this.ContentResolver, imagePath);
        this.dimensions = new HashMap<>();
        this.piecesMalPlacees = new HashMap<>();
        this.piecesBienPlacees = new HashMap<>();
        this.dimensionsPieces();

    }

    public void dimensionsPieces(){

        int Height = this.image.getHeight();
        int Width = this.image.getWidth();

        ArrayList<Integer> listHeight = new ArrayList<>() ;
        ArrayList<Integer> listWidth = new ArrayList<>() ;


        for ( int i = 50 ; i < Height / 4 ; i ++ ){
            // Diviseur de Hauteur et permet d'avoir >=  4 pieces
            if ( Height % i == 0){
                listHeight.add(i) ;
            }
        }

        for ( int i = 50 ; i < Width / 4 ; i ++ ){
            // Diviseur de Largeur et permet d'avoir >=  4 pieces
            if ( Width % i == 0){
                listWidth.add(i) ;
            }
        }

        HashMap<Integer,Integer> resultat = new HashMap<>();

        for (Integer width : listWidth) {
            for (Integer height : listHeight) {
                double ratio = (double) width / height;
                if (ratio > 0.66 && ratio < 1.33) {
                    resultat.put(width,height);
                }
            }
        }

        // Nombre de pieces en largueur divise la largueur de l'image
        // Nombre de pieces en hauteur divise la hatuteur de l'image
        // Ratio de < 1.33.
        // Au moins 50pixel de cotés.
        // 4 Pieces par dimensions

    }

    public HashMap<Integer, HashMap<Integer, Integer>> getPiecesMalPlacees() {
        return piecesMalPlacees;
    }

    public void setPiecesMalPlacees(HashMap<Integer, HashMap<Integer, Integer>> piecesMalPlacees) {
        this.piecesMalPlacees = piecesMalPlacees;
    }

    public HashMap<Integer, HashMap<Integer, Integer>> getPiecesBienPlacees() {
        return piecesBienPlacees;
    }

    public void setPiecesBienPlacees(HashMap<Integer, HashMap<Integer, Integer>> piecesBienPlacees) {
        this.piecesBienPlacees = piecesBienPlacees;
    }
}
