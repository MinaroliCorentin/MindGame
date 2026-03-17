package com.example.mindgame;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;


import java.util.ArrayList;
import java.util.HashMap;

import data.PuzzleModel;

public class ConfigActivty extends AppCompatActivity implements View.OnClickListener{

    private ImageView previewImage ;
    private Spinner comboNbPieces ;
    private Button SuppPhoto ;
    private Button ChoisirPhoto ;
    private Button PrendrePhoto ;
    private Button ValiderPhoto;
    private Bitmap imageActuelle;

    private ActivityResultLauncher<Intent> cameraLauncher ;
    private ActivityResultLauncher<String> galerieLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.config);

        previewImage = findViewById(R.id.imageView);
        previewImage.setImageResource(R.drawable.default_imgview);

        comboNbPieces = findViewById(R.id.DispoPieces);

        setupCameraLauncher();
        setupGalerieLauncher();
        setupButtons();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.ma_toolbar);
        setSupportActionBar(toolbar);

    }

    /**
     * Méthode dédiée à la configuration du retour de l'appareil photo
     */
    private void setupCameraLauncher() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        if (extras != null) {
                            Bitmap imageBitmap = (Bitmap) extras.get("data");
                            imageActuelle = imageBitmap;
                            previewImage.setImageBitmap(imageBitmap);
                            calculerGrille();
                        }
                    } else {
                        Toast.makeText(this, "Photo annulée", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }


    /**
     * Méthode dédiée à l'activation des boutons
     */
    private void setupButtons() {
        findViewById(R.id.SuppPhoto).setOnClickListener(this);
        findViewById(R.id.ChoisirPhoto).setOnClickListener(this);
        findViewById(R.id.PrendrePhoto).setOnClickListener(this);
        findViewById(R.id.ValiderPhoto).setOnClickListener(this);
    }

    public void prendrePhoto() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(takePictureIntent);
    }

    public void choisirPhoto() {
        galerieLauncher.launch("image/*");
    }

    private void setupGalerieLauncher() {
        galerieLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        try {
                            ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), uri);
                            imageActuelle = ImageDecoder.decodeBitmap(source);
                            previewImage.setImageBitmap(imageActuelle);
                            calculerGrille();
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Erreur lors du chargement de l'image", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Sélection annulée", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    @Override
    public void onClick(View v) {

        if (v.getId() == R.id.PrendrePhoto) {
            prendrePhoto();
        }
        if ( v.getId() == R.id.ChoisirPhoto){
            choisirPhoto();
        }
        if ( v.getId() == R.id.SuppPhoto){
            SupprimerPhoto();
        }
        if ( v.getId() == R.id.ValiderPhoto){
            lancerJeu();
        }
    }

    public void calculerGrille() {
        if (imageActuelle != null) {
            PuzzleModel puzzle = new PuzzleModel("MonPuzzle", imageActuelle);
            HashMap<Integer, Integer> dimensionsPossibles = puzzle.getDimensions();
            if (!dimensionsPossibles.isEmpty()) {
                ArrayList<String> affichageDimensions = new ArrayList<>();
                for (HashMap.Entry<Integer, Integer> entry : dimensionsPossibles.entrySet()) {
                    affichageDimensions.add(entry.getKey() + " x " + entry.getValue() + " Pieces ");
                }
                this.comboNbPieces.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, affichageDimensions));
                this.comboNbPieces.setSelection(0);
            } else {
                Toast.makeText(this, "Aucune grille possible", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Veuillez d'abord choisir une image", Toast.LENGTH_SHORT).show();
        }
    }

    public void lancerJeu(){

    }

    public void SupprimerPhoto(){

        this.previewImage.setImageDrawable(null);
        this.imageActuelle = null ;
        previewImage.setImageResource(R.drawable.default_imgview);
        this.comboNbPieces.setAdapter(null);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.menu_item, menu);
        return true ;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.downloading) {
            Toast.makeText(this, "Action Downloading cliquée", Toast.LENGTH_SHORT).show();
            // Ajoute ton code de téléchargement ici
            return true;
        }

        if (id == R.id.upload) {
            Toast.makeText(this, "Action Upload cliquée", Toast.LENGTH_SHORT).show();
            // Ajoute ton code d'upload ici
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
