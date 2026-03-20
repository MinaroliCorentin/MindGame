package data;

import android.view.View;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.mindgame.R;

public class PieceViewHolder extends RecyclerView.ViewHolder {
    ImageView imagePiece;

    public PieceViewHolder( View itemView) {
        super(itemView);
        imagePiece = itemView.findViewById(R.id.imagePieceSeule);
    }
}