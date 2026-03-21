package com.example.mindgame;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;

import data.PiecesAdapter;
import data.PiecesModel;
import data.PuzzleModel;

public class MainActivity extends AppCompatActivity implements View.OnClickListener{

    private RecyclerView PiecesLibres ;
    private Button btnRotationPlus ;
    private Button btnRotationMoins ;
    private FrameLayout zoneDeJeu ;
    private Button btnVoirModele ;

    private Bitmap imageDeBase ;
    private PuzzleModel puzzleModel ;

    // Obtenu avec les intents
    private Uri uriCourant;
    private String nom ;
    private int largeurPiece ;
    private int hauteurPiece ;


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

        setupComposant();
        recupererInfos();

    }

    public void setupComposant(){

        this.PiecesLibres = findViewById(R.id.recyclerView);
        this.btnRotationPlus = findViewById(R.id.RotationPlus);
        this.btnRotationMoins = findViewById(R.id.RotationMoins);
        this.btnVoirModele = findViewById(R.id.VoirModele);
        this.zoneDeJeu = findViewById(R.id.zoneDeJeu);
        this.btnVoirModele.setOnClickListener(this);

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
                this.puzzleModel = new PuzzleModel(this.nom, imageDeBase);
                this.puzzleModel.setPiecesLibres(monSpliter.genererPieces());
                Collections.shuffle(this.puzzleModel.getPiecesLibres());

                // Définir comment afficher la liste ( Gauche -> Droite )
                androidx.recyclerview.widget.LinearLayoutManager layoutManager =
                        new androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false);
                this.PiecesLibres.setLayoutManager(layoutManager);

                // Adapter qui va remplir la recyclerView
                PiecesAdapter adapter = new PiecesAdapter(this.puzzleModel.getPiecesLibres());
                this.PiecesLibres.setAdapter(adapter);

                ZoneDeJeuDragListener dragListener = new ZoneDeJeuDragListener(this, this.puzzleModel, this.largeurPiece, this.hauteurPiece);
                this.zoneDeJeu.setOnDragListener(dragListener);

                setupFrameLayout(imageDeBase.getWidth(), imageDeBase.getHeight());

                Toast.makeText(this, "Puzzle pret : " + this.puzzleModel.getPiecesLibres().size() + " pièce crée ", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void setupFrameLayout(int largeurParfaite, int hauteurParfaite){

        ConstraintLayout.LayoutParams paramsZone = (ConstraintLayout.LayoutParams) this.zoneDeJeu.getLayoutParams();

        // On dit au FrameLayout de s'adapter aux contraintes de l'écran (0 = MATCH_CONSTRAINT)
        paramsZone.width = ConstraintLayout.LayoutParams.MATCH_CONSTRAINT; // 0
        paramsZone.height = ConstraintLayout.LayoutParams.MATCH_CONSTRAINT; // 0

        // Proportion exacte
        paramsZone.dimensionRatio = largeurParfaite + ":" + hauteurParfaite;

        //  marge pour que la table de jeu ne touche pas les bords de l'écran
        paramsZone.setMargins(32, 32, 32, 32);

        this.zoneDeJeu.setLayoutParams(paramsZone);
    }

    public void mettreAJourPiecesLibres(){

    }

    @SuppressLint("NotifyDataSetChanged")
    public void onPiecesDrop(PiecesModel p){

        this.puzzleModel.getPiecesLibres().remove(p);
        this.puzzleModel.getPiecesPosees().add(p);
        // MAJ
        if (this.PiecesLibres.getAdapter() != null) {
            this.PiecesLibres.getAdapter().notifyDataSetChanged();
        }
    }

    public void afficherAlerte(){

    }

    public void zoom(){

    }

    public void afficherImage(){

        Intent intentVisualisation = new Intent(this, Visualisation.class);
        intentVisualisation.putExtra("URI", this.uriCourant);
        intentVisualisation.putExtra("Hauteur", this.hauteurPiece);
        intentVisualisation.putExtra("Largeur", this.largeurPiece);
        startActivity(intentVisualisation);

    }


    @Override
    public void onClick(View v) {

        if (v.getId() == R.id.VoirModele) {
            Toast.makeText(this, "TEST VISUALISATION", Toast.LENGTH_SHORT).show();
            afficherImage();
        }

        }


}