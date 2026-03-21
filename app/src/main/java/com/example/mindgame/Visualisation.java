package com.example.mindgame;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Visualisation extends AppCompatActivity {

    private ImageView imageView2;
    private Button Retour;

    private int largeurPieces ;
    private int hauteurPieces ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_visualisation);


        this.imageView2 = findViewById(R.id.imageView2);
        this.Retour = findViewById(R.id.Retour);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        // Passage de l'URI car Bitmap == bug
        if (intent != null ) {
            Uri imageUri = intent.getParcelableExtra("URI");
            this.imageView2.setImageURI(imageUri);
            this.hauteurPieces = intent.getIntExtra("Hauteur", 0) ;
            this.largeurPieces = intent.getIntExtra("Largeur", 0) ;


            try {

                ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), imageUri);
                Bitmap image = ImageDecoder.decodeBitmap(source);
                Spliter monSpliter = new Spliter(image, largeurPieces, hauteurPieces);
                this.imageView2.setImageBitmap(monSpliter.getPrevisualisationGrille());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }


        this.Retour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ( v.getId() == R.id.Retour) {
                    finish();
                }
            }
        });
    }
}