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
    private ActivityResultLauncher<Intent> galerieLauncher ;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.config);

        previewImage = findViewById(R.id.imageView);

        // 1. On appelle nos méthodes d'initialisation pour garder le onCreate très propre
        setupCameraLauncher();
        setupButtons();

    }

    /**
     * Méthode dédiée à la configuration du retour de l'appareil photo
     */
    private void setupCameraLauncher() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    // Utilisation d'une fonction lambda (->) pour rendre le code encore plus court et lisible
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

    public void choisirPhoto(){
        Intent takePictureIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI );
        startActivityForResult(takePictureIntent, 3);

    }

    protected void setupGalerieLauncher(int requestCode, int ResultCode, Intent data) {
        super.onActivityResult(requestCode, ResultCode, data);
        if (ResultCode == RESULT_OK && data != null){
            this.imageUri = data.getData();
            this.previewImage = findViewById(R.id.imageView);
            previewImage.setImageURI(this.imageUri);

        }


    }




    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.PrendrePhoto) {
            prendrePhoto();
        }
        if ( v.getId() == R.id.ChoisirPhoto){
            choisirPhoto();
        }
    }


    public void calculerGrille(){

    }

    public void lancerJeu(){

    }



    public void ChoisirPhoto(){

    }

    public void SupprimerPhoto(){

    }
}
