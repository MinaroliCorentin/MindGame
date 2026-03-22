package com.example.mindgame;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipDescription;
import android.view.DragEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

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

                    FrameLayout.LayoutParams paramsView = new FrameLayout.LayoutParams(largeurPiece, hauteurPiece);
                    pieceView.setLayoutParams(paramsView);

                    // Position de départ
                    pieceView.setX(event.getX() - (largeurPiece / 2f));
                    pieceView.setY(event.getY() - (hauteurPiece / 2f));

                    // Ecouteur ne prend que une var final
                    final PiecesModel pieceFinale = pieceTrouvee;

                    pieceView.setOnTouchListener(new View.OnTouchListener() {

                        // Variables locales du glissement
                        private float lastTouchX, lastTouchY;

                        @Override
                        public boolean onTouch(View view, android.view.MotionEvent event) {
                            switch (event.getAction()) {

                                case android.view.MotionEvent.ACTION_DOWN:
                                    // Quand on pose le doigt, on mémorise sa position exacte sur l'écran
                                    lastTouchX = event.getRawX();
                                    lastTouchY = event.getRawY();
                                    view.bringToFront();
                                    break;

                                case android.view.MotionEvent.ACTION_MOVE:
                                    // On récupère le zoom actuel
                                    float zoomActuel = mainActivity.getScaleFactor();

                                    // Mouvement physique sur l'écran du telephone
                                    float dxScreen = event.getRawX() - lastTouchX;
                                    float dyScreen = event.getRawY() - lastTouchY;

                                    // On divise par le zoom pour adapter à la table
                                    float dxBoard = dxScreen / zoomActuel;
                                    float dyBoard = dyScreen / zoomActuel;

                                    // On calcule la nouvelle position de la pièce
                                    float nouvellePositionX = view.getX() + dxBoard;
                                    float nouvellePositionY = view.getY() + dyBoard;

                                    // Empêcher la pièce de sortir du FrameLayout
                                    nouvellePositionX = Math.max(0, Math.min(nouvellePositionX, tableDeJeu.getWidth() - view.getWidth()));
                                    nouvellePositionY = Math.max(0, Math.min(nouvellePositionY, tableDeJeu.getHeight() - view.getHeight()));

                                    // On applique la position
                                    view.setX(nouvellePositionX);
                                    view.setY(nouvellePositionY);

                                    // On met à jour l'ancienne position du doigt pour le prochain mouvement
                                    lastTouchX = event.getRawX();
                                    lastTouchY = event.getRawY();
                                    break;

                                case android.view.MotionEvent.ACTION_UP:
                                    // L'Aimantation (Snap to Grid) avec les coordonnées actuelles de la vue
                                    float positionAimanteeX = Math.round(view.getX() / (float) largeurPiece) * largeurPiece;
                                    float positionAimanteeY = Math.round(view.getY() / (float) hauteurPiece) * hauteurPiece;

                                    // Déplace physiquement l'image
                                    view.setX(positionAimanteeX);
                                    view.setY(positionAimanteeY);

                                    // Met à jour le modèle
                                    pieceFinale.setColActuelle(positionAimanteeX);
                                    pieceFinale.setLigActuelle(positionAimanteeY);

                                    // Verifie si la pièce est à la bonne place
                                    if (pieceFinale.estBienPlacee()) {
                                        view.setOnTouchListener(null);
                                        Toast.makeText(mainActivity, "Bravo, bien placé !", Toast.LENGTH_SHORT).show();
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

            case DragEvent.ACTION_DRAG_ENDED:
                return true;

            default:
                break;
        }
        return false;
    }
}