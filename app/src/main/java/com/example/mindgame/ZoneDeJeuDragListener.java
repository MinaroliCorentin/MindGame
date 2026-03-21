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

    private float nouvellePositionY ;
    private float nouvellePositionX ;

    private PiecesModel pieceTrouvee ;

    public ZoneDeJeuDragListener(MainActivity activity, PuzzleModel model, int largeur, int hauteur) {
        this.mainActivity = activity;
        this.puzzleModel = model;
        this.largeurPiece = largeur;
        this.hauteurPiece = hauteur;
        this.pieceTrouvee = null ;
        this.nouvellePositionY = 0.0f ;
        this.nouvellePositionX = 0.0f ;

    }

    // Enleve le warning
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
                this.pieceTrouvee = null;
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

                    // Position
                    pieceView.setX(event.getX() - (largeurPiece / 2f));
                    pieceView.setY(event.getY() - (hauteurPiece / 2f));

                    pieceView.setOnTouchListener(new View.OnTouchListener() {
                        // Variables pour mémoriser l'écart entre le centre de la pièce et le doigt
                        private float dX, dY;

                        @Override
                        public boolean onTouch(View view, android.view.MotionEvent event) {
                            switch (event.getAction()) {

                                case android.view.MotionEvent.ACTION_DOWN:
                                    // Quand on pose le doigt, on calcule le décalage initial
                                    dX = view.getX() - event.getRawX();
                                    dY = view.getY() - event.getRawY();
                                    view.bringToFront();

                                    break;

                                case android.view.MotionEvent.ACTION_MOVE:
                                    // Quand on glisse le doigt, on calcule la nouvelle position
                                    nouvellePositionX = event.getRawX() + dX;
                                    nouvellePositionY = event.getRawY() + dY;

                                    // Empêcher la pièce de sortir du FrameLayout
                                    // On limite X entre 0 et (LargeurTable - LargeurPièce)
                                    nouvellePositionX = Math.max(0, Math.min(nouvellePositionX, tableDeJeu.getWidth() - view.getWidth()));
                                    // On limite Y entre 0 et (HauteurTable - HauteurPièce)
                                    nouvellePositionY = Math.max(0, Math.min(nouvellePositionY, tableDeJeu.getHeight() - view.getHeight()));

                                    // On déplace visuellement l'image
                                    view.setX(nouvellePositionX);
                                    view.setY(nouvellePositionY);
                                    break;

                                    // Lever doigt
                                case android.view.MotionEvent.ACTION_UP:
                                    // (Snap to Grid)
                                    // On divise la position par la taille d'une pièce, on arrondit à l'entier le plus proche,
                                    // puis on remultiplie par la taille pour obtenir la coordonnée parfaite de la grille.
                                    float positionAimanteeX = Math.round(nouvellePositionX / (float) largeurPiece) * largeurPiece;
                                    float positionAimanteeY = Math.round(nouvellePositionY / (float) hauteurPiece) * hauteurPiece;

                                    //  Déplace physiquement l'image à cet emplacement parfait
                                    view.setX(positionAimanteeX);
                                    view.setY(positionAimanteeY);

                                    // Met à jour le modèle avec ces nouvelles coordonnées parfaites
                                    pieceTrouvee.setColActuelle(positionAimanteeX);
                                    pieceTrouvee.setLigActuelle(positionAimanteeY);

                                    // Verifie si la pieces est à la bonne place
                                    if (pieceTrouvee.estBienPlacee()) {

                                        // Desactive le TouchListener pour "verrouiller" la pièce !
                                        view.setOnTouchListener(null);

                                        Toast.makeText(mainActivity, "Bravo, bien placé !", Toast.LENGTH_SHORT).show();
                                    }

                                    view.performClick();
                                    break;
                                default:
                                    return false;
                            }
                            return true; // On indique qu'on a géré l'événement
                        }
                    });
                    // -------------------------------------------------------------------

                    // On ajoute la pièce sur la table
                    tableDeJeu.addView(pieceView);

                    // On prévient MainActivity pour mettre à jour les listes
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