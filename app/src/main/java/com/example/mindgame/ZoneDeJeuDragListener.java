package com.example.mindgame;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipDescription;
import android.view.DragEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import data.PiecesModel;
import data.PuzzleModel;

public class ZoneDeJeuDragListener implements View.OnDragListener {

    private MainActivity mainActivity;
    private PuzzleModel puzzleModel;
    private int largeurPiece;
    private int hauteurPiece;

    public ZoneDeJeuDragListener(MainActivity activity, PuzzleModel model, int largeur, int hauteur) {
        this.mainActivity = activity;
        this.puzzleModel = model;
        this.largeurPiece = largeur;
        this.hauteurPiece = hauteur;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onDrag(View v, DragEvent event) {

        FrameLayout tableDeJeu = (FrameLayout) v;

        switch (event.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED:
                if (event.getClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN)) {
                    return true;
                }
                return false;

            case DragEvent.ACTION_DROP:
                // Récupération de l'ID
                ClipData.Item item = event.getClipData().getItemAt(0);
                int pieceId;
                try {
                    pieceId = Integer.parseInt(item.getText().toString());
                } catch (NumberFormatException e) {
                    return false;
                }

                // Recherche de la pièce dans le modèle
                PiecesModel pieceTrouvee = null;
                for (PiecesModel p : puzzleModel.getPiecesLibres()) {
                    if (p.getId() == pieceId) {
                        pieceTrouvee = p;
                        break;
                    }
                }

                if (pieceTrouvee != null) {

                    ImageView pieceView = new ImageView(mainActivity);
                    pieceView.setImageBitmap(pieceTrouvee.getImage());
                    pieceView.setRotation(pieceTrouvee.getRotation().getAngle());

                    FrameLayout.LayoutParams paramsView = new FrameLayout.LayoutParams(largeurPiece, hauteurPiece);
                    pieceView.setLayoutParams(paramsView);

                    // Position de départ
                    pieceView.setX(event.getX() - (largeurPiece / 2f));
                    pieceView.setY(event.getY() - (hauteurPiece / 2f));

                    // Ecouteur ne prend que une pieces final
                    final PiecesModel pieceFinale = pieceTrouvee;

                    android.view.GestureDetector detecteurPiece = new android.view.GestureDetector(mainActivity, new android.view.GestureDetector.SimpleOnGestureListener() {

                        // Dire au capteur d'écouter dès qu'on pose le doigt
                        @Override
                        public boolean onDown(@NonNull android.view.MotionEvent e) {
                            return true;
                        }

                        @Override
                        public boolean onSingleTapConfirmed(@NonNull android.view.MotionEvent e) {
                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(@NonNull android.view.MotionEvent e) {
                            pieceFinale.pivoterDroite();
                            pieceView.setRotation(pieceView.getRotation() + 90f);
                            return true;
                        }

                        @Override
                        public void onLongPress(@NonNull android.view.MotionEvent e) {
                        }
                    });

                    // L'écouteur de toucher de la pièce
                    pieceView.setOnTouchListener(new View.OnTouchListener() {

                        private float lastTouchX, lastTouchY;

                        @Override
                        public boolean onTouch(View view, android.view.MotionEvent event) {

                            // On informe le détecteur du mouvement,
                            detecteurPiece.onTouchEvent(event);

                            // On exécute ta logique de glissement normalement
                            switch (event.getAction()) {

                                case android.view.MotionEvent.ACTION_DOWN:
                                    lastTouchX = event.getRawX();
                                    lastTouchY = event.getRawY();
                                    view.bringToFront();
                                    break;

                                case android.view.MotionEvent.ACTION_MOVE:
                                    float zoomActuel = mainActivity.getScaleFactor();

                                    // Deplacement physique
                                    float dxScreen = event.getRawX() - lastTouchX;
                                    float dyScreen = event.getRawY() - lastTouchY;

                                    // Deplacement en fonctin du zoom
                                    float dxBoard = dxScreen / zoomActuel;
                                    float dyBoard = dyScreen / zoomActuel;

                                    // Nouvelle position
                                    float nouvellePositionX = view.getX() + dxBoard;
                                    float nouvellePositionY = view.getY() + dyBoard;

                                    // Empeche la piece de sortie de l'écran
                                    nouvellePositionX = Math.max(0, Math.min(nouvellePositionX, tableDeJeu.getWidth() - view.getWidth()));
                                    nouvellePositionY = Math.max(0, Math.min(nouvellePositionY, tableDeJeu.getHeight() - view.getHeight()));

                                    // Applique nouvelle postion
                                    view.setX(nouvellePositionX);
                                    view.setY(nouvellePositionY);

                                    // Maj Toucher
                                    lastTouchX = event.getRawX();
                                    lastTouchY = event.getRawY();
                                    break;

                                case android.view.MotionEvent.ACTION_UP:
                                    // Aimantation (Snap to Grid)
                                    float positionAimanteeX = Math.round(view.getX() / (float) largeurPiece) * largeurPiece;
                                    float positionAimanteeY = Math.round(view.getY() / (float) hauteurPiece) * hauteurPiece;

                                    view.setX(positionAimanteeX);
                                    view.setY(positionAimanteeY);

                                    pieceFinale.setColActuelle(positionAimanteeX);
                                    pieceFinale.setLigActuelle(positionAimanteeY);

                                    if (pieceFinale.estBienPlacee()) {
                                        view.setOnTouchListener(null);
                                        Toast.makeText(mainActivity, "Bravo, la pièce est bien placée !", Toast.LENGTH_LONG).show();
                                    } else {
                                        Toast.makeText(mainActivity, "la pièce est mal placée !", Toast.LENGTH_LONG).show();
                                    }

                                    // Vérification de l'état de la partie
                                    if (mainActivity.EtatPartie()) {
                                        mainActivity.afficherPopupFinJeu();
                                    }

                                    view.performClick();
                                    break;


                                default:
                                    return false;
                            }
                            return true;
                        }
                    });

                    // On ajoute la pièce sur la table
                    tableDeJeu.addView(pieceView);

                    // On prévient MainActivity
                    mainActivity.onPiecesDrop(pieceTrouvee);
                }
                return true;

            default:
                break;
        }
        return false;
    }
}