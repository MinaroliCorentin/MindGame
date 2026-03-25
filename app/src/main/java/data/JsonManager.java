package data;

import android.content.Context;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class JsonManager {

    // Context Requis parce que AndroidStudio  ¯\_(ツ)_/¯
    private Context context;
    private PuzzleModel puzzleModel;

    public JsonManager(Context context, PuzzleModel puzzleModel){
        this.context = context;
        this.puzzleModel = puzzleModel;
    }

    public void sauvegarderPartie(String nomPartie, String uriImage, int largeurPiece, int hauteurPiece) {
        try {
            JSONObject sauvegarde = new JSONObject();

            // Sauvegarde des données
            sauvegarde.put("nom_partie", nomPartie);

            if (uriImage != null) {
                sauvegarde.put("uri_image", uriImage);
            }
            if ( largeurPiece != -1 && hauteurPiece != -1 ) {
                sauvegarde.put("largeur_piece", largeurPiece);
                sauvegarde.put("hauteur_piece", hauteurPiece);
            }


            // Pieces posees
            JSONArray arrayPiecesPosees = new JSONArray();
            if (this.puzzleModel != null ) {
                for (PiecesModel piece : this.puzzleModel.getPiecesPosees()) {
                    JSONObject objPiece = new JSONObject();
                    objPiece.put("id", piece.getId());
                    objPiece.put("x", piece.getColActuelle());
                    objPiece.put("y", piece.getLigActuelle());
                    objPiece.put("rotation", piece.getRotation().getAngle());
                    arrayPiecesPosees.put(objPiece);
                }
            }
            sauvegarde.put("pieces_posees", arrayPiecesPosees);

            // pieces libres
            JSONArray arrayPiecesLibres = new JSONArray();
            if (this.puzzleModel != null && this.puzzleModel.getPiecesLibres() != null) {
                for (PiecesModel piece : this.puzzleModel.getPiecesLibres()) {
                    arrayPiecesLibres.put(piece.getId());
                }
            }
            sauvegarde.put("pieces_libres", arrayPiecesLibres);

            // Ecriture dans le fichier
            String nomFichier = nomPartie + ".json";
            FileOutputStream fos = context.openFileOutput(nomFichier, Context.MODE_PRIVATE);
            fos.write(sauvegarde.toString().getBytes());
            fos.close();
            Toast.makeText(context, "Partie sauvegardée !", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Erreur lors de la sauvegarde", Toast.LENGTH_SHORT).show();
        }
    }

    public JSONObject chargerPartie(String nomFichier) {
        try {
            // Lecture avec context.openFileInput
            if (!nomFichier.endsWith(".json")) {
                nomFichier = nomFichier + ".json";
            }
            FileInputStream fis = context.openFileInput(nomFichier);
            InputStreamReader isr = new InputStreamReader(fis);
            BufferedReader bufferedReader = new BufferedReader(isr);
            StringBuilder stringBuilder = new StringBuilder();
            String ligne;

            while ((ligne = bufferedReader.readLine()) != null) {
                stringBuilder.append(ligne);
            }
            fis.close();

            String jsonTexte = stringBuilder.toString();
            return new JSONObject(jsonTexte);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Aucune sauvegarde trouvée", Toast.LENGTH_SHORT).show();
            return null;
        }
    }
}