package com.example.recetario;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.recetario.R;
import com.example.recetario.Receta;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class DetalleReceta extends AppCompatActivity {

    private ImageView imgRecetaDetalle;
    private TextView tvNombreReceta, tvPersonas, tvTiempo, tvDificultad;
    private TextView tvIngredientes, tvPreparacion;
    private ImageButton btnRegresar;
    private FloatingActionButton fabEditar, fabCompartir;
    private CollapsingToolbarLayout collapsingToolbar;

    private Receta receta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_receta);

        inicializarVistas();
        obtenerReceta();
        mostrarDatosReceta();
        configurarBotones();
    }

    private void inicializarVistas() {
        imgRecetaDetalle = findViewById(R.id.imgRecetaDetalle);
        tvNombreReceta = findViewById(R.id.tvNombreReceta);
        tvPersonas = findViewById(R.id.tvPersonas);
        tvTiempo = findViewById(R.id.tvTiempo);
        tvDificultad = findViewById(R.id.tvDificultad);
        tvIngredientes = findViewById(R.id.tvIngredientes);
        tvPreparacion = findViewById(R.id.tvPreparacion);
        btnRegresar = findViewById(R.id.btnRegresar);
        fabEditar = findViewById(R.id.fabEditar);
        fabCompartir = findViewById(R.id.fabCompartir);
        collapsingToolbar = findViewById(R.id.collapsingToolbar);
    }

    private void obtenerReceta() {
        Intent intent = getIntent();
        receta = (Receta) intent.getSerializableExtra("receta");

        if (receta == null) {
            finish();
            return;
        }
    }

    private void mostrarDatosReceta() {
        // Título
        tvNombreReceta.setText(receta.getNombre());
        collapsingToolbar.setTitle(receta.getNombre());

        // Información básica
        tvPersonas.setText(String.valueOf(receta.getPersonas()));
        tvTiempo.setText(String.valueOf(receta.getTiempo()));
        tvDificultad.setText(receta.getDificultad());

        // Color de dificultad
        switch (receta.getDificultad().toLowerCase()) {
            case "fácil":
                tvDificultad.setTextColor(getResources().getColor(android.R.color.holo_green_light));
                break;
            case "medio":
                tvDificultad.setTextColor(getResources().getColor(android.R.color.holo_orange_light));
                break;
            case "difícil":
                tvDificultad.setTextColor(getResources().getColor(android.R.color.holo_red_light));
                break;
            default:
                tvDificultad.setTextColor(getResources().getColor(android.R.color.white));
                break;
        }

        // Ingredientes - formatear con viñetas si no las tiene
        String ingredientes = receta.getIngredientes();
        if (!ingredientes.contains("•") && !ingredientes.contains("-")) {
            StringBuilder formateado = new StringBuilder();
            String[] lineas = ingredientes.split("\n");
            for (String linea : lineas) {
                if (!linea.trim().isEmpty()) {
                    formateado.append("• ").append(linea.trim()).append("\n");
                }
            }
            tvIngredientes.setText(formateado.toString().trim());
        } else {
            tvIngredientes.setText(ingredientes);
        }

        // Preparación - formatear con números si no los tiene
        String preparacion = receta.getPreparacion();
        if (!preparacion.matches(".*\\d+\\..*")) {
            StringBuilder formateado = new StringBuilder();
            String[] lineas = preparacion.split("\n");
            int contador = 1;
            for (String linea : lineas) {
                if (!linea.trim().isEmpty()) {
                    formateado.append(contador).append(". ").append(linea.trim()).append("\n\n");
                    contador++;
                }
            }
            tvPreparacion.setText(formateado.toString().trim());
        } else {
            tvPreparacion.setText(preparacion);
        }

        // Cargar imagen
        if (receta.getImagenUrl() != null && !receta.getImagenUrl().isEmpty()) {
            Glide.with(this)
                    .load(receta.getImagenUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(imgRecetaDetalle);
        } else {
            imgRecetaDetalle.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    private void configurarBotones() {
        btnRegresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        fabEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetalleReceta.this, agregar_receta.class);
                intent.putExtra("receta", receta);
                intent.putExtra("modo", "editar");
                startActivity(intent);
            }
        });

        fabCompartir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                compartirReceta();
            }
        });
    }

    private void compartirReceta() {
        String textoCompartir = "🍽️ " + receta.getNombre() + "\n\n" +
                "👥 Para " + receta.getPersonas() + " personas\n" +
                "⏱️ " + receta.getTiempo() + " minutos\n" +
                "📊 Dificultad: " + receta.getDificultad() + "\n\n" +
                "📝 INGREDIENTES:\n" + receta.getIngredientes() + "\n\n" +
                "👨‍🍳 PREPARACIÓN:\n" + receta.getPreparacion();

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, receta.getNombre());
        intent.putExtra(Intent.EXTRA_TEXT, textoCompartir);
        startActivity(Intent.createChooser(intent, "Compartir receta"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar datos si la receta fue editada
        if (receta != null) {
            mostrarDatosReceta();
        }
    }
}