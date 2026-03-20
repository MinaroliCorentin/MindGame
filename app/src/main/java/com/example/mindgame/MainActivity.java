package com.example.mindgame;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

import data.PiecesAdapter;
import data.PiecesModel;
import data.PuzzleModel;

public class MainActivity extends AppCompatActivity {

    private RecyclerView PiecesLibres ;
    private Button btnRotation ;
    private Button btnZoomPlus ;
    private Button btnZoomMoins ;
    private Button btnVoirModele ;
    private Intent lancerAffichage ;
    private ImageView imageView ;

    // Obtenu avec les intents
    private Uri uriCourant;
    private String nom ;
    private int largeurPiece ;
    private int hauteurPiece ;

    private Bitmap imageDeBase ;

    private PuzzleModel puzzleModel ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        this.imageView = findViewById(R.id.imageView);
        this.PiecesLibres = findViewById(R.id.recyclerView);
        recupererInfos();

    }

    public void recupererInfos() {
        Intent intent = getIntent();
        if (intent != null) {
            this.nom = intent.getStringExtra("NOM_PUZZLE");
            this.uriCourant = intent.getParcelableExtra("URI");
            this.largeurPiece = intent.getIntExtra("LARGEUR", 0);
            this.hauteurPiece = intent.getIntExtra("HAUTEUR", 0);

            try {
                ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), uriCourant);
                this.imageDeBase = ImageDecoder.decodeBitmap(source);
                Spliter monSpliter = new Spliter(imageDeBase, this.largeurPiece, this.hauteurPiece);
                this.imageView.setImageBitmap(monSpliter.getImageParfaite());
                this.puzzleModel = new PuzzleModel(this.nom, imageDeBase);
                this.puzzleModel.setPiecesLibres(monSpliter.genererPieces());
                Collections.shuffle(this.puzzleModel.getPiecesLibres());

                // . Définir comment afficher la liste ( Gauche -> Droite )
                androidx.recyclerview.widget.LinearLayoutManager layoutManager =
                        new androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false);
                this.PiecesLibres.setLayoutManager(layoutManager);

                // Adapter qui va remplir la recyclerView
                PiecesAdapter adapter = new PiecesAdapter(this.puzzleModel.getPiecesLibres());
                this.PiecesLibres.setAdapter(adapter);

                Toast.makeText(this, "Puzzle pret : " + this.puzzleModel.getPiecesLibres().size() + " pièce crée ", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void mettreAJourPiecesLibres(){

    }

    public void onPiecesDrop(PiecesModel p){

    }

    public void afficherAlerte(){

    }

    public void zoom(){

    }

    public Visualisation afficherImage(){
        return null ;
    }


}