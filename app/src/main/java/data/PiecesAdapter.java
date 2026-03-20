package data;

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

        // On récupère la pièce correspondant à cette case
        PiecesModel pieceActuelle = listePieces.get(position);

        // On met le Bitmap généré par le Spliter dans l'ImageView !
        holder.imagePiece.setImageBitmap(pieceActuelle.getImage());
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