package com.example.mindgame;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.GestureDetectorCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Collections;

import data.PiecesAdapter;
import data.PiecesModel;
import data.PuzzleModel;

// https://developer.android.com/develop/ui/views/touch-and-input/gestures/detector?hl=fr
public class MainActivity extends AppCompatActivity implements View.OnClickListener, GestureDetector.OnGestureListener, GestureDetector.OnDoubleTapListener {

    private RecyclerView PiecesLibres ;
    private FrameLayout zoneDeJeu ;
    private Button btnVoirModele ;

    private Bitmap imageDeBase ;
    private PuzzleModel puzzleModel ;

    // Obtenu avec les intents
    private Uri uriCourant;
    private String nom ;
    private int largeurPiece ;
    private int hauteurPiece ;

    // Truc honteusement volé sur https://stackoverflow.com/questions/71508901/zoom-in-out-and-scroll-or-fling-only-framelayout
    private android.view.ScaleGestureDetector mScaleDetector;
    private float mScaleFactor = 1.0f;
    private android.view.GestureDetector gestureDetector;


    //https://developer.android.com/develop/ui/views/touch-and-input/gestures/detector?hl=fr
    private static final String DEBUG_TAG = "Gestures";
    private GestureDetectorCompat mDetector;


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

        this.gestureDetector = new android.view.GestureDetector(this, this);
        this.gestureDetector.setOnDoubleTapListener(this);
        setupComposant();
        recupererInfos();

        mDetector = new GestureDetectorCompat(this,this);
        mDetector.setOnDoubleTapListener(this);

    }

    public void setupComposant(){

        this.PiecesLibres = findViewById(R.id.recyclerView);
        this.btnVoirModele = findViewById(R.id.VoirModele);
        this.zoneDeJeu = findViewById(R.id.zoneDeJeu);
        Toolbar toolbar = findViewById(R.id.ma_toolbar);
        setSupportActionBar(toolbar);


        mScaleDetector = new android.view.ScaleGestureDetector(this, new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(android.view.ScaleGestureDetector detector) {

                // Zoom avec les doigts
                float zoomPrecedent = mScaleFactor;
                mScaleFactor *= detector.getScaleFactor();
                mScaleFactor = Math.max(0.05f, Math.min(mScaleFactor, 3.0f));

                zoneDeJeu.setScaleX(mScaleFactor);
                zoneDeJeu.setScaleY(mScaleFactor);

                float focusX = detector.getFocusX();
                float focusY = detector.getFocusY();
                float ratioScale = mScaleFactor / zoomPrecedent;

                // On calcule le point exact sur la table (en ignorant les marges de l'écran)
                float pViewX = focusX - zoneDeJeu.getLeft();
                float pViewY = focusY - zoneDeJeu.getTop();

                // On compense le zoom pour que le pixel sous le doigt reste immobile !
                float nouvelleTranslationX = pViewX - ((pViewX - zoneDeJeu.getTranslationX()) * ratioScale);
                float nouvelleTranslationY = pViewY - ((pViewY - zoneDeJeu.getTranslationY()) * ratioScale);

                zoneDeJeu.setTranslationX(nouvelleTranslationX);
                zoneDeJeu.setTranslationY(nouvelleTranslationY);

                return true;
            }
        });

        this.btnVoirModele.setOnClickListener(this);

    }

    public void recupererInfos() {
        Intent intent = getIntent();
        if (intent != null) {

            if ( intent.hasExtra("SAUVEGARDE_JSON")){
                String jsonSauvegarde = intent.getStringExtra("SAUVEGARDE_JSON");
                restaurerPiecesSurPlateau(jsonSauvegarde);
            } else {
                this.nom = intent.getStringExtra("NOM_PUZZLE");
                this.uriCourant = intent.getParcelableExtra("URI");
                this.largeurPiece = intent.getIntExtra("LARGEUR", 0);
                this.hauteurPiece = intent.getIntExtra("HAUTEUR", 0);
            }

            try {
                ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), uriCourant);
                this.imageDeBase = ImageDecoder.decodeBitmap(source);
                Spliter monSpliter = new Spliter(imageDeBase, this.largeurPiece, this.hauteurPiece);
                this.puzzleModel = new PuzzleModel(this.nom, imageDeBase);
                this.puzzleModel.setPiecesLibres(monSpliter.genererPieces());
                // Mélange pieces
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

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void setupFrameLayout(int largeurParfaite, int hauteurParfaite){

        // Dimension plateau
        ConstraintLayout.LayoutParams paramsZone = (ConstraintLayout.LayoutParams) this.zoneDeJeu.getLayoutParams();
        paramsZone.width = largeurParfaite;
        paramsZone.height = hauteurParfaite;

        // Point d'ancrage du zoom
        this.zoneDeJeu.setPivotX(0f);
        this.zoneDeJeu.setPivotY(0f);
        this.zoneDeJeu.setLayoutParams(paramsZone);

        // Applique 80% de la taille réelle au démarrage.
        //this.mScaleFactor = 0.8f;
        this.zoneDeJeu.setScaleX(this.mScaleFactor);
        this.zoneDeJeu.setScaleY(this.mScaleFactor);

        // Ecouteur Ecran global
        View ecranPrincipal = findViewById(R.id.main);
        ecranPrincipal.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                // On transmet les coordonnées pures de l'écran aux détecteurs
                if (mScaleDetector != null) mScaleDetector.onTouchEvent(event);
                if (gestureDetector != null) gestureDetector.onTouchEvent(event);

                return true;
            }
        });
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

    @Override
    public boolean onTouchEvent(MotionEvent event){
        if (this.mDetector.onTouchEvent(event)) {
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean onScroll(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float distanceX, float distanceY) {

        // Navigation sur le plateau de jeu
        float currentX = zoneDeJeu.getTranslationX();
        float currentY = zoneDeJeu.getTranslationY();

        // On la déplace en suivant le doigt
        zoneDeJeu.setTranslationX(currentX - distanceX);
        zoneDeJeu.setTranslationY(currentY - distanceY);

        return true;

    }


    public float getScaleFactor() {
        return this.mScaleFactor;
    }

    // Sert à rien
    @Override
    public boolean onDoubleTap(@NonNull MotionEvent e) {
        return true;
    }

    // Sert à rien
    @Override
    public boolean onDoubleTapEvent(@NonNull MotionEvent e) {
        return true;
    }

    // Sert à rien
    @Override
    public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
        return true;
    }

    // Sert à rien
    @Override
    public boolean onDown(@NonNull MotionEvent e) {
        return false;
    }

    // Sert à rien
    @Override
    public boolean onFling(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float velocityX, float velocityY) {
        return false;
    }

    // Sert à rien
    @Override
    public void onLongPress(@NonNull MotionEvent e) {
    }

    // Sert à rien
    @Override
    public void onShowPress(@NonNull MotionEvent e) {

    }

    // Sert à rien
    @Override
    public boolean onSingleTapUp(@NonNull MotionEvent e) {
        return true;
    }

    public boolean EtatPartie(){

        Log.d("MSG FALSE", "LA FIN DE PARTIE EST DETECTE") ;
        Log.d("TableauL", "Pieces libres" + puzzleModel.getPiecesLibres().size());
        Log.d("TableauP", "Pieces Posees" + puzzleModel.getPiecesPosees().size());


        if (!this.puzzleModel.getPiecesLibres().isEmpty()) {
            return false;
        }

        for (PiecesModel piece : this.puzzleModel.getPiecesPosees()) {
            Log.d("Pieces : " + piece.getId(), "Piece lig actuel : " + piece.getLigActuelle() + "Piece lig cor : " + piece.getLigCorrecte() + "Piece col actuel : " + piece.getColActuelle() + " Piece col corr : " + piece.getColCorrecte());
        }

        for (PiecesModel piece : this.puzzleModel.getPiecesPosees()) {
            if (!piece.estBienPlacee()) {
                return false;
            }
        }

        Log.d("MSG TRUE", "LA FIN DE PARTIE EST DETECTE") ;

        return true ;

    }

    public void afficherPopupFinJeu() {
        // Création du constructeur de la boîte de dialogue
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Puzzle Terminé");
        builder.setMessage("Le Puzzle a été remplit.");

        // Empêche l'utilisateur de fermer la popup en cliquant à l'extérieur
        builder.setCancelable(false);

        // Ajout du bouton principal et de sa logique
        builder.setPositiveButton("Retour à l'écran de configuration", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(MainActivity.this, ConfigActivity.class);
                startActivity(intent);
            }
        });

        // Affichage de la popup
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.menu_item, menu);
        return true ;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.chargement) {

            Log.d("Chargement","");
            faireSauvegarde();
            Toast.makeText(this, "Partie sauvegardée. Retour au menu pour charger.", Toast.LENGTH_LONG).show();

            // renvoie vers l'écran Introduction pour choisir le fichier à charger
            Intent intent = new Intent(MainActivity.this, Introduction.class);
            startActivity(intent);
            finish(); // Nettoyage memoire
            return true;
        }


        if (id == R.id.sauvegarde) {

            Log.d("Sauvegarde","");
            faireSauvegarde();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Méthode pour centraliser la logique de sauvegarde
    private void faireSauvegarde() {
        if (this.puzzleModel != null) {
            // On instancie le JsonManager avec le contexte (this) et le modèle
            data.JsonManager jsonManager = new data.JsonManager(this, this.puzzleModel);

            // On récupère l'URI sous forme de texte (s'il existe)
            String uriString = (this.uriCourant != null) ? this.uriCourant.toString() : null;

            // On lance la sauvegarde (le Toast de confirmation est déjà géré dans JsonManager)
            jsonManager.sauvegarderPartie(this.nom, uriString, this.largeurPiece, this.hauteurPiece);
        }
    }

    private void restaurerPiecesSurPlateau(String jsonString) {
        try {
            org.json.JSONObject sauvegarde = new org.json.JSONObject(jsonString);
            org.json.JSONArray arrayPiecesPosees = sauvegarde.getJSONArray("pieces_posees");

            // Liste temporaire pour mémoriser les pièces à enlever du RecyclerView
            java.util.ArrayList<data.PiecesModel> piecesAEnlever = new java.util.ArrayList<>();

            for (int i = 0; i < arrayPiecesPosees.length(); i++) {
                org.json.JSONObject objPiece = arrayPiecesPosees.getJSONObject(i);

                int idSauvegarde = objPiece.getInt("id");
                float x = (float) objPiece.getDouble("x");
                float y = (float) objPiece.getDouble("y");
                float angle = (float) objPiece.getDouble("rotation");

                // On cherche cette pièce dans notre modèle
                for (data.PiecesModel piece : this.puzzleModel.getPiecesLibres()) {
                    if (piece.getId() == idSauvegarde) {

                        // MAJ  des coordonnées
                        piece.setColActuelle(x);
                        piece.setLigActuelle(y);
                        piece.setRotation(angle);

                        this.puzzleModel.getPiecesPosees().add(piece);
                        piecesAEnlever.add(piece);

                        // Création visuelle sur le plateau
                        android.widget.ImageView pieceView = new android.widget.ImageView(this);
                        pieceView.setImageBitmap(piece.getImage());
                        pieceView.setX(x);
                        pieceView.setY(y);
                        pieceView.setRotation(angle);

                        // On remet l'écouteur de clic pour pouvoir continuer à la faire tourner si besoin
                        pieceView.setOnClickListener(this);

                        // On l'ajoute au FrameLayout
                        this.zoneDeJeu.addView(pieceView);
                        break;
                    }
                }
            }

            // On retire les pieces posées de la liste des pieces libres
            this.puzzleModel.getPiecesLibres().removeAll(piecesAEnlever);

            // Refresh RecyclerV
            if (this.PiecesLibres.getAdapter() != null) {
                this.PiecesLibres.getAdapter().notifyDataSetChanged();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}