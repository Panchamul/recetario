package com.example.recetario;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Menu extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);

    }

    //Entradas
    public void entradas (View view){
        Intent i = new Intent(this, RecetaEntrada.class);
        startActivity(i);
    }

    //Ensaladas
    public void ensalada (View view){
        Intent i = new Intent(this, RecetaEnsa.class);
        startActivity(i);
    }

    //fuerte
    public void fuerte (View view){
        Intent i = new Intent(this, RecetaFuerte.class);
        startActivity(i);
    }

    //oriental
    public void oriente (View view){
        Intent i = new Intent(this, RecetaFuerte.class);
        startActivity(i);
    }
    //postres
    public void postres (View view){
        Intent i = new Intent(this, RecetaPostre.class);
        startActivity(i);
    }

    //bebidas
    public void bebidas (View view){
        Intent i = new Intent(this, RecetaBebida.class);
        startActivity(i);
    }
//
    public void volver (View view){
        Intent i = new Intent(this, MainActivity.class);
        startActivity(i);
    }
}