package data;

import static data.Rotation.DEG_0;

import android.graphics.Bitmap;
import data.Rotation;
import java.util.Random;

public class PiecesModel {

    // Id de la piece
    private int id ;

    // Ligne ou la piece devrait être
    private int ligCorrecte ;
    // Colonne ou la piece devrait être
    private int colCorrecte;

    // Ligne actuelle de la piece
    private int ligActuelle ;
    // Colonne actuelle de la piece
    private int colActuelle;

    private Rotation rotation;
    private Enum Forme ;

    private Bitmap Image ;
    
    public PiecesModel(){

        Random random = new Random();
        int rand = random.nextInt(4);
        this.rotation = Rotation.values()[rand];

    }

    public boolean estBienPlacee(){

        return this.ligActuelle == this.ligCorrecte && this.colActuelle == this.colCorrecte;

    }

    public void changerRotation(){

        String rotation = String.valueOf(this.getRotation());
        switch (rotation){
            case "DEG_0" :
                this.setForme(data.Rotation.DEG_90);
                break ;
            case "DEG_90" :
                this.setForme(data.Rotation.DEG_180);
                break ;
            case "DEG_180" :
                this.setForme(data.Rotation.DEG_270);
                break ;
            case "DEG_270" :
                this.setForme(data.Rotation.DEG_0);
                break ;
        }

    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLigCorrecte() {
        return ligCorrecte;
    }

    public void setLigCorrecte(int ligCorrecte) {
        this.ligCorrecte = ligCorrecte;
    }

    public int getColCorrecte() {
        return colCorrecte;
    }

    public void setColCorrecte(int colCorrecte) {
        this.colCorrecte = colCorrecte;
    }

    public int getLigActuelle() {
        return ligActuelle;
    }

    public void setLigActuelle(int ligActuelle) {
        this.ligActuelle = ligActuelle;
    }

    public int getColActuelle() {
        return colActuelle;
    }

    public void setColActuelle(int colActuelle) {
        this.colActuelle = colActuelle;
    }

    public Enum getRotation() {
        return Rotation;
    }

    public void setRotation(Enum rotation) {
        Rotation = rotation;
    }

    public Enum getForme() {
        return Forme;
    }

    public void setForme(Enum forme) {
        Forme = forme;
    }

    public Bitmap getImage() {
        return Image;
    }

    public void setImage(Bitmap image) {
        Image = image;
    }
}
