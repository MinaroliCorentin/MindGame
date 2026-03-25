package com.example.mindgame;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.util.Objects;

import data.JsonManager;

public class Introduction extends AppCompatActivity implements View.OnClickListener {

    private Button ChargerPartie ;
    private Button LancerNouvellePartie ;
    private TextInputEditText textInputEditText;
    private TextInputLayout textInputLayout ;
    private TextInputEditText nomJson;
    private TextInputLayout textInputLayoutJSON ;
    private String textObtenu ;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_introduction);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        this.ChargerPartie = findViewById(R.id.ChargerPartie);
        this.LancerNouvellePartie = findViewById(R.id.LancerNouvellePartie);
        this.textInputEditText = findViewById(R.id.textInputEditTextNom);
        this.textInputLayout = findViewById(R.id.textInputLayoutNom);
        this.textObtenu = "" ;
        this.nomJson = findViewById(R.id.nomJson);
        this.textInputLayoutJSON = findViewById(R.id.textInputLayoutJSON);

        this.ChargerPartie.setOnClickListener(this);
        this.LancerNouvellePartie.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {

        if (v.getId() == R.id.ChargerPartie) {
            chargerPartie() ;
        }
        if ( v.getId() == R.id.LancerNouvellePartie){
            LancerPartie() ;
        }
    }

    public void chargerPartie(){
        JsonManager jsonManager = new JsonManager(this, null);
        JSONObject sauvegarde = jsonManager.chargerPartie(Objects.requireNonNull(this.nomJson.getText()).toString().trim());

        if (sauvegarde != null) {
            try {
                String nom = sauvegarde.getString("nom_partie");

                // optString -> Si uri_image n'existe pas, uriString vaudra null.
                String uriString = sauvegarde.optString("uri_image", null);

                int largeur = sauvegarde.getInt("largeur_piece");
                int hauteur = sauvegarde.getInt("hauteur_piece");

                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("NOM_PUZZLE", nom);
                // On transforme le String en Uri grâce à Uri.parse() !
                if (uriString != null && !uriString.isEmpty()) {
                    intent.putExtra("URI", android.net.Uri.parse(uriString));
                }
                intent.putExtra("LARGEUR", largeur);
                intent.putExtra("HAUTEUR", hauteur);
                startActivity(intent);

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Erreur lors de la lecture des données", Toast.LENGTH_SHORT).show();
            }
        }


    }

    public void LancerPartie(){

        this.textObtenu = Objects.requireNonNull(this.textInputEditText.getText()).toString().trim();
        if (this.textObtenu.isEmpty()){
            Toast.makeText(this, "Il faut renseigner un nom", Toast.LENGTH_SHORT).show();
        } else {
            Intent intent = new Intent(this, ConfigActivity.class) ;
            intent.putExtra("NOM_JOUEUR", this.textObtenu);
            startActivity(intent);
        }
    }

}