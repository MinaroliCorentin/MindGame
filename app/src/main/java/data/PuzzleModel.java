package data;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;

import java.util.ArrayList;

public class PuzzleModel {

    private String nom ;

    private Uri imagePath ;

    private Bitmap image ;

    int nbLignes ;

    int nbColonnes ;

    public PuzzleModel(Intent data){

        this.imagePath = data.getData();
        //this.image = MediaStore.Images.Media.getBitmap(this.ContentResolver, imagePath);

    }

    public PiecesModel[] initialiserPieces(){

        PiecesModel piecesModel = new PiecesModel();

        int Height = this.image.getHeight();
        int Width = this.image.getWidth();

        ArrayList<Integer> heightArrayList = new ArrayList<>();
        ArrayList<Integer> widthArrayList = new ArrayList<>();


        for ( int i = 50 ; i < Height ; i++ ){
            if ( Height % i == 0 ) heightArrayList.add(i);
        }


        for ( int i = 50 ; i < Width ; i++ ){
            if ( Width % i == 0 ) widthArrayList.add(i);
        }

        // Nombre de pieces en largueur divise la largueur de l'image
        // Nombre de pieces en hauteur divise la hatuteur de l'image
        // Ratio de < 1.33.
        // Au moins 50pixel de cotés.
        // 4 Pieces par dimensions

    }

}
