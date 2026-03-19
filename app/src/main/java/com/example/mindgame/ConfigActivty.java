package com.example.mindgame;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.View;
import android.widget.AdapterView;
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

    private PuzzleModel puzzleModel ;
    private String nom ;

    private Uri uri ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        this.nom = "tmp" ;
        this.puzzleModel = new PuzzleModel(this.nom, null);
        this.uri = null ;

        super.onCreate(savedInstanceState);
        setContentView(R.layout.config);

        previewImage = findViewById(R.id.imageView);
        previewImage.setImageResource(R.drawable.default_imgview);

        comboNbPieces = findViewById(R.id.DispoPieces);
        setupEcouteurComboNbPieces();

        setupCameraLauncher();
        setupGalerieLauncher();
        setupButtons();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.ma_toolbar);
        setSupportActionBar(toolbar);

    }


    public void setupEcouteurComboNbPieces(){

        this.comboNbPieces.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (imageActuelle != null) {
                    previsualisationGrille();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Cas si rien n'est selectionné, alors on ne fait rien
            }
        });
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

                            this.uri = uri ;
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
        Toast.makeText(this, "Taille image : " + imageActuelle.getWidth() + "x" + imageActuelle.getHeight(), Toast.LENGTH_LONG).show();
        if (imageActuelle != null) {

            this.puzzleModel.setImage(imageActuelle);
            this.puzzleModel.dimensionsPieces();
            HashMap<Integer, Integer> dimensionsPossibles = this.puzzleModel.getDimensions();
            if (!dimensionsPossibles.isEmpty()) {
                ArrayList<String> affichageDimensions = new ArrayList<>();
                for (HashMap.Entry<Integer, Integer> entry : dimensionsPossibles.entrySet()) {
                    affichageDimensions.add(entry.getKey() + " x " + entry.getValue() + " Pieces ");
                }
                this.comboNbPieces.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, affichageDimensions));
                this.comboNbPieces.setSelection(0);
                // Appel de previsualisation de la grille
                previsualisationGrille();
            } else {
                Toast.makeText(this, "Aucune grille possible", Toast.LENGTH_SHORT).show();
            }
            previsualisationGrille();
        } else {
            Toast.makeText(this, "Veuillez d'abord choisir une image", Toast.LENGTH_SHORT).show();
        }
    }

    public void previsualisationGrille() {

        if (this.comboNbPieces.getSelectedItem() == null || this.imageActuelle == null) {
            return;
        }

        String choix = this.comboNbPieces.getSelectedItem().toString();
        String[] mots = choix.split(" ");

        int largeurPieces;
        int hauteurPieces;

        try {
            largeurPieces = Integer.parseInt(mots[0]);
            hauteurPieces = Integer.parseInt(mots[2]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            Toast.makeText(this, "Erreur de lecture des dimensions", Toast.LENGTH_SHORT).show();
            return;
        }

        Spliter monSpliter = new Spliter(this.imageActuelle, largeurPieces, hauteurPieces);

        Bitmap imageQuadrillee = monSpliter.previsualisationGrille();
        if (imageQuadrillee != null) {
            this.previewImage.setImageBitmap(imageQuadrillee);
        }
    }


    public void lancerJeu(){


        if ( this.comboNbPieces.getSelectedItem() != null ) {

            String choix = this.comboNbPieces.getSelectedItem().toString();
            String[] mots = choix.split(" ");

            int largeur = -1 ;
            int hauteur = -1 ;

            try {
                largeur = Integer.parseInt(mots[0]);
                hauteur = Integer.parseInt(mots[2]);
            } catch (NumberFormatException e) {
                throw new RuntimeException(e);
            }

            Intent intentMindGameActivity = new Intent(this, MainActivity.class);

            if ( this.uri == null) Toast.makeText(this, "UriNULL", Toast.LENGTH_SHORT).show();
            if ( this.nom == null) Toast.makeText(this, "NomNULL", Toast.LENGTH_SHORT).show();
            if (  largeur == -1) Toast.makeText(this, "Largeur", Toast.LENGTH_SHORT).show();
            if ( hauteur == -1) Toast.makeText(this, "Hauteur", Toast.LENGTH_SHORT).show();


            intentMindGameActivity.putExtra("LARGEUR", largeur);
            intentMindGameActivity.putExtra("HAUTEUR", hauteur);
            intentMindGameActivity.putExtra("NOM_PUZZLE", this.nom);
            intentMindGameActivity.putExtra("URI", this.uri);
            startActivity(intentMindGameActivity);


        }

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
            return true;
        }

        if (id == R.id.upload) {
            Toast.makeText(this, "Action Upload cliquée", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
