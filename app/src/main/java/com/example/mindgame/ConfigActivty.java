package com.example.mindgame;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ConfigActivty extends AppCompatActivity implements View.OnClickListener{

    private ImageView previewImage ;
    private Spinner comboNbPieces ;
    private Button SuppPhoto ;
    private Button ChoisirPhoto ;
    private Button PrendrePhoto ;
    private Button ValiderPhoto;
    private Uri imageUri ;

    private ActivityResultLauncher<Intent> cameraLauncher ;
    private ActivityResultLauncher<String> galerieLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.config);

        previewImage = findViewById(R.id.imageView);

        setupCameraLauncher();
        setupGalerieLauncher();
        setupButtons();
        SupprimerPhoto();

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
                            previewImage.setImageBitmap(imageBitmap);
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
                        this.imageUri = uri;
                        previewImage.setImageURI(uri);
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


    public void calculerGrille(){



    }

    public void lancerJeu(){

    }

    public void SupprimerPhoto(){

        this.previewImage.setImageDrawable(null);
        this.imageUri = null ;

    }
}
