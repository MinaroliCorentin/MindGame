package data;

import static data.Rotation.DEG_0;

import android.graphics.Bitmap;
import data.Rotation;

import java.util.HashMap;
import java.util.Random;

public class PiecesModel {

    // Id de la piece
    private int id ;
    // Ligne ou la piece devrait être
    private float ligCorrecte ;
    // Colonne ou la piece devrait être
    private float colCorrecte;
    // Ligne actuelle de la piece
    private float ligActuelle ;
    // Colonne actuelle de la piece
    private float colActuelle;
    private Rotation rotation;
    private Forme forme ;
    private Bitmap image ;





    public PiecesModel(){

        Random random = new Random();
        int rand = random.nextInt(4);
        this.rotation = Rotation.values()[rand];
        this.id = GenerateurID.getInstance().getNextID();
        this.forme = Forme.Rectangle ;

    }

    public void pivoterDroite() {
        switch (this.rotation) {
            case DEG_0:
                this.rotation = Rotation.DEG_90;
                break;
            case DEG_90:
                this.rotation = Rotation.DEG_180;
                break;
            case DEG_180:
                this.rotation = Rotation.DEG_270;
                break;
            case DEG_270:
                this.rotation = Rotation.DEG_0;
                break;
        }
    }

    public void pivoterGauche() {
        switch (this.rotation) {
            case DEG_0:
                this.rotation = Rotation.DEG_270;
                break;
            case DEG_90:
                this.rotation = Rotation.DEG_0;
                break;
            case DEG_180:
                this.rotation = Rotation.DEG_90;
                break;
            case DEG_270:
                this.rotation = Rotation.DEG_180;
                break;
        }
    }

    public boolean estBienPlacee(){

        return ( this.colActuelle == this.colCorrecte && this.ligActuelle == this.ligCorrecte) ;

    }

    public Rotation getRotation() {
        return this.rotation;
    }

    public void setForme(Forme forme) {
        this.forme = forme;
    }

    public Bitmap getImage() {
        return image;
    }

    public void setImage(Bitmap image) {
        this.image = image;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public float getLigCorrecte() {
        return ligCorrecte;
    }

    public void setLigCorrecte(float ligCorrecte) {
        this.ligCorrecte = ligCorrecte;
    }

    public float getColCorrecte() {
        return colCorrecte;
    }

    public void setColCorrecte(float colCorrecte) {
        this.colCorrecte = colCorrecte;
    }

    public float getLigActuelle() {
        return ligActuelle;
    }

    public void setLigActuelle(float ligActuelle) {
        this.ligActuelle = ligActuelle;
    }

    public float getColActuelle() {
        return colActuelle;
    }

    public void setColActuelle(float colActuelle) {
        this.colActuelle = colActuelle;
    }
}
