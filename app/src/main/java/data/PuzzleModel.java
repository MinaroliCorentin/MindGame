package data;

import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.HashMap;

public class PuzzleModel {

    private String nom ;
    private Bitmap image ;
    private HashMap<Integer, Integer> dimensions ;

    private ArrayList<WrapperPieces> wrapp ;

    ArrayList<PiecesModel> piecesLibres ;
    ArrayList<PiecesModel> piecesPosees ;

    public PuzzleModel(String nom, Bitmap image){

        this.nom = nom ;
        this.image = image;
        this.dimensions = new HashMap<>();
        this.piecesLibres = new ArrayList<>();
        this.wrapp = new ArrayList<>();
        this.piecesPosees = new ArrayList<>();
        this.dimensionsPieces();

    }

    public void dimensionsPieces() {


        // Minimum 50px
        // 4 pièces par dimension
        // Diviseur parfait
        // Ratio 1.33

        if (this.image == null) return;

        this.wrapp.clear();

        int height = this.image.getHeight();
        int width = this.image.getWidth();

        ArrayList<Integer> listHeight = new ArrayList<>();
        ArrayList<Integer> listWidth = new ArrayList<>();

        for (int w = 50; w <= width / 4; w++) {
            if (width % w == 0) {
                listWidth.add(w);
            }
        }

        for (int h = 50; h <= height / 4; h++) {
            if (height % h == 0) {
                listHeight.add(h);
            }
        }

        for (Integer w : listWidth) {
            for (Integer h : listHeight) {
                double ratio = (double) w / h;
                if (ratio < (double) 4 /3 && ratio > (double) 2 /3 ) {

                    // Permet de ne pas avoir d'erreur de virgule car division entière
                    int nbColonnes = width / w;
                    int nbLignes = height / h;
                    int totalPieces = nbColonnes * nbLignes;

                        // Ajout au Wrapper
                        data.WrapperPieces config = new data.WrapperPieces(h, w);
                        config.setNbPieces(totalPieces);
                        config.setNbPiecesLargueur(nbColonnes);
                        config.setNbPiecesLongeur(nbLignes);
                        this.wrapp.add(config);
                }
            }
        }

        // Sort Taille
        java.util.Collections.sort(this.wrapp, new java.util.Comparator<data.WrapperPieces>() {
            @Override
            public int compare(data.WrapperPieces w1, data.WrapperPieces w2) {
                return Integer.compare(w1.getNbPieces(), w2.getNbPieces());
            }
        });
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

    public ArrayList<WrapperPieces> getWrapp() {
        return this.wrapp;
    }

}
