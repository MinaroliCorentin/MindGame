package data;

import android.content.ClipData;
import android.content.ClipDescription;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mindgame.R;

import java.util.ArrayList;

public class PiecesAdapter extends RecyclerView.Adapter<PiecesAdapter.PieceViewHolder> {

    private ArrayList<PiecesModel> listePieces;

    public PiecesAdapter(ArrayList<PiecesModel> listePieces) {
        this.listePieces = listePieces;
    }

    @Override
    public PieceViewHolder onCreateViewHolder( ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_piece, parent, false);
        return new PieceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(PieceViewHolder holder, int position) {

        //  pièce correspondant à cette case
        PiecesModel pieceActuelle = listePieces.get(position);
        holder.imagePiece.setImageBitmap(pieceActuelle.getImage());

        holder.imagePiece.setRotation(pieceActuelle.getRotation().getAngle());

        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                // ID de la pièce à envoyer
                ClipData.Item item = new ClipData.Item(String.valueOf(pieceActuelle.getId()));
                ClipData dragData = new ClipData("PIECE_PUZZLE", new String[]{ClipDescription.MIMETYPE_TEXT_PLAIN}, item);
                // Ombrage
                View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(holder.imagePiece);
                // Lance le DragDrop
                v.startDragAndDrop(dragData, shadowBuilder, null, 0);
                return true;
            }
        });

    }

    @Override
    public int getItemCount() {
        // Dit au RecyclerView combien d'éléments afficher
        return listePieces.size();
    }

    // PieceViewHolder
    public static class PieceViewHolder extends RecyclerView.ViewHolder {
        ImageView imagePiece;

        public PieceViewHolder(@NonNull View itemView) {
            super(itemView);
            imagePiece = itemView.findViewById(R.id.imagePieceSeule);
        }
    }
}