package com.example.mindgame;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;


import java.util.ArrayList;

import data.PuzzleModel;

public class ConfigActivity extends AppCompatActivity implements View.OnClickListener{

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
    private static final int REQUEST_IMAGE_CAPTURE = 1 ;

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
        this.cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        try {

                            ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), this.uri);
                            this.imageActuelle = ImageDecoder.decodeBitmap(source);
                            this.imageActuelle = this.imageActuelle.copy(Bitmap.Config.ARGB_8888, true);
                            this.previewImage.setImageBitmap(this.imageActuelle);
                            preparerMenuDeroulant();
                            calculerGrille();

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Erreur photo", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        this.comboNbPieces.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                calculerGrille();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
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

        android.content.ContentValues values = new android.content.ContentValues();
        values.put(android.provider.MediaStore.Images.Media.TITLE, "Photo_Puzzle");
        this.uri = getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        Intent takePictureIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        takePictureIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, this.uri);
        this.cameraLauncher.launch(takePictureIntent);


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
                            preparerMenuDeroulant();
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
        this.comboNbPieces.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                calculerGrille();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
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
        if (this.imageActuelle != null && this.comboNbPieces.getSelectedItem() != null) {

            // recupération position du choix dans le menu
            int indexChoisi = this.comboNbPieces.getSelectedItemPosition();

            // Wrapper correspondant à ce choix
            data.WrapperPieces configChoisie = this.puzzleModel.getWrapp().get(indexChoisi);
            int largeurPiece = configChoisie.getLargeur();
            int hauteurPiece = configChoisie.getLongueur();

            // Dessin grille
            Spliter spliter = new Spliter(this.imageActuelle, largeurPiece, hauteurPiece);
            this.previewImage.setImageBitmap(spliter.getPrevisualisationGrille());
        }
    }

    private void preparerMenuDeroulant() {
        if (this.imageActuelle == null) return;

        this.puzzleModel.setImage(this.imageActuelle);
        this.puzzleModel.dimensionsPieces();

        ArrayList<data.WrapperPieces> configurations = this.puzzleModel.getWrapp();
        ArrayList<String> spinnerLabels = new ArrayList<String>();

        // Ajout dans le spinner des choix du Wrapper
        for (data.WrapperPieces config : configurations) {
            String texte = config.getNbPieces() + " pièces ( " + config.getNbPiecesLargueur() + " x " + config.getNbPiecesLongeur() + " )";
            spinnerLabels.add(texte);
        }

        // menu déroulant
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                spinnerLabels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.comboNbPieces.setAdapter(adapter);
    }

    public void previsualisationGrille() {
        calculerGrille();
    }


    public void lancerJeu(){

        if ( this.comboNbPieces.getSelectedItem() != null ) {

            // On récupère la position du choix dans le Spinner
            int indexChoisi = this.comboNbPieces.getSelectedItemPosition();

            //  Dimension du Wrapper correspondant depuis la liste
            data.WrapperPieces configChoisie = this.puzzleModel.getWrapp().get(indexChoisi);
            int largeur = configChoisie.getLargeur();
            int hauteur = configChoisie.getLongueur();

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
