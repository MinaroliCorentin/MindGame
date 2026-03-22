package com.example.mindgame;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import java.util.ArrayList;
import data.GenerateurID;
import data.PiecesModel;

public class Spliter {

    private Bitmap imageOriginale;
    private int largeurPiece;
    private int hauteurPiece;

    private int largeurParfaite;
    private int hauteurParfaite;

    public Spliter(Bitmap photo, int largeurPiece, int hauteurPiece) {
        this.imageOriginale = photo;
        this.largeurPiece = largeurPiece;
        this.hauteurPiece = hauteurPiece;

        // Dès la création du Spliter, on calcule la géométrie parfaite ne profitant de la division entiere
        int nbColonnes = photo.getWidth() / largeurPiece;
        int nbLignes = photo.getHeight() / hauteurPiece;

        // On définit la taille idéale de l'image
        this.largeurParfaite = nbColonnes * largeurPiece;
        this.hauteurParfaite = nbLignes * hauteurPiece;
    }

    // Fournit image recadrée au pixel près
    public Bitmap getImageParfaite() {
        return Bitmap.createBitmap(this.imageOriginale, 0, 0, this.largeurParfaite, this.hauteurParfaite);
    }

    public Bitmap getPrevisualisationGrille() {
        Bitmap imageGrille = getImageParfaite().copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(imageGrille);
        Paint pinceau = new Paint();
        pinceau.setColor(Color.BLACK);
        pinceau.setStrokeWidth(5f);

        for (int y = this.hauteurPiece; y < this.hauteurParfaite; y += this.hauteurPiece) {
            canvas.drawLine(0, y, this.largeurParfaite, y, pinceau);
        }
        for (int x = this.largeurPiece; x < this.largeurParfaite; x += this.largeurPiece) {
            canvas.drawLine(x, 0, x, this.hauteurParfaite, pinceau);
        }
        return imageGrille;
    }

    public ArrayList<PiecesModel> genererPieces() {
        ArrayList<PiecesModel> listePieces = new ArrayList<>();
        Bitmap imageParfaite = getImageParfaite();

        for (int y = 0; y < this.hauteurParfaite; y += this.hauteurPiece) {
            for (int x = 0; x < this.largeurParfaite; x += this.largeurPiece) {
                Bitmap morceau = Bitmap.createBitmap(imageParfaite, x, y, this.largeurPiece, this.hauteurPiece);

                PiecesModel piece = new PiecesModel();
                piece.setImage(morceau);
                piece.setId(GenerateurID.getInstance().getNextID());
                piece.setColCorrecte(x);
                piece.setLigCorrecte(y);
                piece.setLigActuelle(0);
                piece.setColActuelle(0);
                listePieces.add(piece);
            }
        }
        return listePieces;
    }
}