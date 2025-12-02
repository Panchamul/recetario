package com.example.recetario;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recetario.R;
import com.example.recetario.RecetasAdapter;
import com.example.recetario.DatabaseHelper;
import com.example.recetario.Receta;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class RecetaBebida extends AppCompatActivity implements RecetasAdapter.OnRecetaClickListener {

    private RecyclerView recyclerViewRecetas;
    private RecetasAdapter adapter;
    private List<Receta> listaRecetas;
    private EditText etBuscador;
    private ImageButton btnLimpiarBusqueda, btnRegresar;
    private FloatingActionButton fabAgregarReceta;
    private LinearLayout layoutSinRecetas, btnMenuInicio, btnMenuAgregar;
    private TextView tvTituloCategoria;

    private DatabaseHelper databaseHelper;
    private String categoria;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receta_bebida);

        // Inicializar base de datos
        databaseHelper = new DatabaseHelper(this);

        // Obtener categoría del Intent
        categoria = getIntent().getStringExtra("categoria");
        if (categoria == null) {
            categoria = "Todas";
        }

        inicializarVistas();
        configurarRecyclerView();
        configurarBuscador();
        configurarBotones();
        cargarRecetas();
    }

    private void inicializarVistas() {
        recyclerViewRecetas = findViewById(R.id.recyclerViewRecetas);
        etBuscador = findViewById(R.id.etBuscador);
        btnLimpiarBusqueda = findViewById(R.id.btnLimpiarBusqueda);
        btnRegresar = findViewById(R.id.btnRegresar);
        fabAgregarReceta = findViewById(R.id.fabAgregarReceta);
        layoutSinRecetas = findViewById(R.id.layoutSinRecetas);
        btnMenuInicio = findViewById(R.id.btnMenuInicio);
        btnMenuAgregar = findViewById(R.id.btnMenuAgregar);
        tvTituloCategoria = findViewById(R.id.tvTituloCategoria);

        // Establecer título según categoría
        tvTituloCategoria.setText(categoria);
    }

    private void configurarRecyclerView() {
        listaRecetas = new ArrayList<>();
        adapter = new RecetasAdapter(this, listaRecetas, this);
        recyclerViewRecetas.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRecetas.setAdapter(adapter);
    }

    private void configurarBuscador() {
        etBuscador.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
                btnLimpiarBusqueda.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                actualizarVisibilidadSinRecetas();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnLimpiarBusqueda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etBuscador.setText("");
            }
        });
    }

    private void configurarBotones() {
        btnRegresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        fabAgregarReceta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RecetaBebida.this, agregar_receta.class);
                intent.putExtra("categoria", categoria);
                startActivity(intent);
            }
        });

        btnMenuInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ir al menú principal
                finish();
            }
        });

        btnMenuAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RecetaBebida.this, agregar_receta.class);
                intent.putExtra("categoria", categoria);
                startActivity(intent);
            }
        });
    }

    private void cargarRecetas() {
        listaRecetas.clear();

        // Cargar recetas desde la base de datos según la categoría
        if (categoria.equals("Todas")) {
            listaRecetas.addAll(databaseHelper.obtenerTodasLasRecetas());
        } else {
            listaRecetas.addAll(databaseHelper.obtenerRecetasPorCategoria(categoria));
        }

        adapter.actualizarLista(listaRecetas);
        actualizarVisibilidadSinRecetas();
    }

    private void actualizarVisibilidadSinRecetas() {
        if (adapter.getItemCount() == 0) {
            layoutSinRecetas.setVisibility(View.VISIBLE);
            recyclerViewRecetas.setVisibility(View.GONE);
        } else {
            layoutSinRecetas.setVisibility(View.GONE);
            recyclerViewRecetas.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarRecetas();
    }

    // Implementación de la interface OnRecetaClickListener
    @Override
    public void onRecetaClick(Receta receta) {
        // Abrir detalle de la receta
        Intent intent = new Intent(this, DetalleReceta.class);
        intent.putExtra("receta", receta);
        startActivity(intent);
    }

    @Override
    public void onEditarClick(Receta receta) {
        Intent intent = new Intent(this, agregar_receta.class);
        intent.putExtra("receta", receta);
        intent.putExtra("modo", "editar");
        startActivity(intent);
    }

    @Override
    public void onEliminarClick(final Receta receta) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Receta")
                .setMessage("¿Estás seguro de que deseas eliminar esta receta?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    boolean eliminado = databaseHelper.eliminarReceta(receta.getId());
                    if (eliminado) {
                        Toast.makeText(this, "Receta eliminada", Toast.LENGTH_SHORT).show();
                        cargarRecetas();
                    } else {
                        Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onCompartirClick(Receta receta) {
        String textoCompartir = "¡Mira esta receta!\n\n" +
                receta.getNombre() + "\n\n" +
                "Ingredientes:\n" + receta.getIngredientes() + "\n\n" +
                "Preparación:\n" + receta.getPreparacion();

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, receta.getNombre());
        intent.putExtra(Intent.EXTRA_TEXT, textoCompartir);
        startActivity(Intent.createChooser(intent, "Compartir receta"));
    }
}