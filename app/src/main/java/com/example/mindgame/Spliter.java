package com.example.mindgame;

import android.graphics.Bitmap;
import android.graphics.Color;

public class Spliter {

    private Bitmap imageActuelle ;
    private int hauteurPieces ;
    private int largeurPieces ;

    public Spliter(Bitmap photo, int largeurPieces, int hauteurPieces){
        this.imageActuelle = photo ;
        this.largeurPieces = largeurPieces ;
        this.hauteurPieces = hauteurPieces ;
    }

        public Bitmap previsualisationGrille(){


            Bitmap imageAvecGrille = this.imageActuelle.copy(Bitmap.Config.ARGB_8888, true);

            android.graphics.Canvas canvas = new android.graphics.Canvas(imageAvecGrille);
            android.graphics.Paint pinceau = new android.graphics.Paint();
            pinceau.setColor(Color.BLACK);
            pinceau.setStrokeWidth(5f); // Épaisseur du trait

            // Horizontale
            for (int y = this.hauteurPieces; y < imageAvecGrille.getHeight(); y += this.hauteurPieces) {
                // drawLine(departX, departY, finX, finY, pinceau)
                canvas.drawLine(0, y, imageAvecGrille.getWidth(), y, pinceau);
            }

            // Vertical
            for (int x = this.largeurPieces; x < imageAvecGrille.getWidth(); x += this.largeurPieces) {
                canvas.drawLine(x, 0, x, imageAvecGrille.getHeight(), pinceau);
            }

            return imageAvecGrille ;
        }
}