package com.example.mindgame;

import android.app.LauncherActivity;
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

public class Introduction extends AppCompatActivity {


    private Button ChargerPartie ;
    private Button LancerNouvellePartie ;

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

    }

    public void LancerPartie(){
        Intent intent = new Intent(this, ConfigActivty.class) ;
        startActivity(intent);
    }

    public Button getChargerPartie() {
        return ChargerPartie;
    }

    public void setChargerPartie(Button chargerPartie) {
        ChargerPartie = chargerPartie;
    }

    public Button getLancerNouvellePartie() {
        return LancerNouvellePartie;
    }

    public void setLancerNouvellePartie(Button lancerNouvellePartie) {
        LancerNouvellePartie = lancerNouvellePartie;
    }
}