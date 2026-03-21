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
    private Bitmap image ;
    private HashMap<Integer, Integer> dimensions ;

    ArrayList<PiecesModel> piecesLibres ;
    ArrayList<PiecesModel> piecesPosees ;

    public PuzzleModel(String nom, Bitmap image){

        this.nom = nom ;
        this.image = image;
        this.dimensions = new HashMap<>();
        this.piecesLibres = new ArrayList<>();
        this.piecesPosees = new ArrayList<>();
        this.dimensionsPieces();

    }

    public void dimensionsPieces(){

        if (this.image == null) return;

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

        for (Integer width : listWidth) {
            for (Integer height : listHeight) {
                double ratio = (double) width / height;
                if (ratio > 0.66 && ratio < 1.33) {
                    this.dimensions.put(width,height);
                }
            }
        }

        // Nombre de pieces en largueur divise la largueur de l'image
        // Nombre de pieces en hauteur divise la hatuteur de l'image
        // Ratio de < 1.33.
        // Au moins 50pixel de cotés.
        // 4 Pieces par dimensions

    }

    public HashMap<Integer, Integer> getDimensions() {
        return dimensions;
    }

    public Bitmap getImage() {
        return image;
    }

    public void setImage(Bitmap image) {
        this.image = image;
    }

    public ArrayList<PiecesModel> getPiecesPosees() {
        return piecesPosees;
    }

    public void setPiecesPosees(ArrayList<PiecesModel> piecesPosees) {
        this.piecesPosees = piecesPosees;
    }

    public ArrayList<PiecesModel> getPiecesLibres() {
        return piecesLibres;
    }

    public void setPiecesLibres(ArrayList<PiecesModel> piecesLibres) {
        this.piecesLibres = piecesLibres;
    }

    public void verifierPieces(PiecesModel piecesModel){

    }
}
