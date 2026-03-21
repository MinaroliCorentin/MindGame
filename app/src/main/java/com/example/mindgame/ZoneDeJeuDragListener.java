package com.example.mindgame;

import android.content.ClipData;
import android.content.ClipDescription;
import android.view.DragEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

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
                    // Création de l'image sur la table
                    ImageView pieceView = new ImageView(mainActivity);
                    pieceView.setImageBitmap(pieceTrouvee.getImage());

                    FrameLayout.LayoutParams paramsView = new FrameLayout.LayoutParams(largeurPiece, hauteurPiece);
                    pieceView.setLayoutParams(paramsView);

                    //  Position pieces
                    pieceView.setX(event.getX() - (largeurPiece / 2f));
                    pieceView.setY(event.getY() - (hauteurPiece / 2f));

                    tableDeJeu.addView(pieceView);

                    //  Previens l'activite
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