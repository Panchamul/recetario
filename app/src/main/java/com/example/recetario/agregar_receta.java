package com.example.recetario;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.recetario.R;
import com.example.recetario.DatabaseHelper;
import com.example.recetario.Receta;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

public class agregar_receta extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView imgReceta;
    private Button btnSeleccionarImagen, btnGuardar, btnEliminar;
    private TextInputEditText etNombreReceta, etPersonas, etTiempo, etIngredientes, etPreparacion;
    private Spinner spinnerCategoria;
    private RadioGroup rgDificultad;
    private RadioButton rbFacil, rbMedio, rbDificil;
    private ImageButton btnRegresar;
    private TextView tvTituloToolbar;
    private LinearLayout btnMenuInicio, btnMenuAgregar;

    private DatabaseHelper databaseHelper;
    private Receta recetaActual;
    private String modoEdicion;
    private Uri imagenUri;
    private String categoriaSeleccionada;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_receta);

        databaseHelper = new DatabaseHelper(this);

        inicializarVistas();
        configurarSpinner();
        obtenerDatosIntent();
        configurarBotones();
    }

    private void inicializarVistas() {
        imgReceta = findViewById(R.id.imgReceta);
        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);
        etNombreReceta = findViewById(R.id.etNombreReceta);
        etPersonas = findViewById(R.id.etPersonas);
        etTiempo = findViewById(R.id.etTiempo);
        etIngredientes = findViewById(R.id.etIngredientes);
        etPreparacion = findViewById(R.id.etPreparacion);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        rgDificultad = findViewById(R.id.rgDificultad);
        rbFacil = findViewById(R.id.rbFacil);
        rbMedio = findViewById(R.id.rbMedio);
        rbDificil = findViewById(R.id.rbDificil);
        btnRegresar = findViewById(R.id.btnRegresar);
        tvTituloToolbar = findViewById(R.id.tvTituloToolbar);
        btnMenuInicio = findViewById(R.id.btnMenuInicio);
        btnMenuAgregar = findViewById(R.id.btnMenuAgregar);
    }

    private void configurarSpinner() {
        String[] categorias = {"Entradas", "Ensaladas", "Platos Fuertes", "Comida Oriental", "Postres", "Bebidas"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categorias);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapter);
    }

    private void obtenerDatosIntent() {
        Intent intent = getIntent();
        modoEdicion = intent.getStringExtra("modo");
        categoriaSeleccionada = intent.getStringExtra("categoria");

        if (modoEdicion != null && modoEdicion.equals("editar")) {
            // Modo edición
            recetaActual = (Receta) intent.getSerializableExtra("receta");
            if (recetaActual != null) {
                cargarDatosReceta();
                tvTituloToolbar.setText("Editar Receta");
                btnEliminar.setVisibility(View.VISIBLE);
            }
        } else {
            // Modo agregar
            tvTituloToolbar.setText("Agregar Receta");
            btnEliminar.setVisibility(View.GONE);

            // Pre-seleccionar categoría si viene del intent
            if (categoriaSeleccionada != null) {
                String[] categorias = {"Entradas", "Ensaladas", "Platos Fuertes", "Comida Oriental", "Postres", "Bebidas"};
                for (int i = 0; i < categorias.length; i++) {
                    if (categorias[i].equals(categoriaSeleccionada)) {
                        spinnerCategoria.setSelection(i);
                        break;
                    }
                }
            }
        }
    }

    private void cargarDatosReceta() {
        etNombreReceta.setText(recetaActual.getNombre());
        etPersonas.setText(String.valueOf(recetaActual.getPersonas()));
        etTiempo.setText(String.valueOf(recetaActual.getTiempo()));
        etIngredientes.setText(recetaActual.getIngredientes());
        etPreparacion.setText(recetaActual.getPreparacion());

        // Seleccionar categoría
        String[] categorias = {"Entradas", "Ensaladas", "Platos Fuertes", "Comida Oriental", "Postres", "Bebidas"};
        for (int i = 0; i < categorias.length; i++) {
            if (categorias[i].equals(recetaActual.getCategoria())) {
                spinnerCategoria.setSelection(i);
                break;
            }
        }

        // Seleccionar dificultad
        switch (recetaActual.getDificultad()) {
            case "Fácil":
                rbFacil.setChecked(true);
                break;
            case "Medio":
                rbMedio.setChecked(true);
                break;
            case "Difícil":
                rbDificil.setChecked(true);
                break;
        }

        // Cargar imagen si existe (en el método cargarDatosReceta)
        if (recetaActual.getImagenUrl() != null && !recetaActual.getImagenUrl().isEmpty()) {
            Glide.with(this)
                    .load(recetaActual.getImagenUrl())
                    .into(imgReceta);
            btnSeleccionarImagen.setVisibility(View.GONE);
        }
    }

    private void configurarBotones() {
        btnRegresar.setOnClickListener(v -> finish());

        btnSeleccionarImagen.setOnClickListener(v -> abrirGaleria());

        btnGuardar.setOnClickListener(v -> guardarReceta());

        btnEliminar.setOnClickListener(v -> confirmarEliminar());

        btnMenuInicio.setOnClickListener(v -> {
            finish();
        });

        btnMenuAgregar.setOnClickListener(v -> {
            // Ya estamos en agregar
        });
    }

    private void abrirGaleria() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Seleccionar Imagen"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            imagenUri = data.getData();

            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imagenUri);
                imgReceta.setImageBitmap(bitmap);
                btnSeleccionarImagen.setVisibility(View.GONE);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error al cargar imagen", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void guardarReceta() {
        // Validar campos
        if (!validarCampos()) {
            return;
        }

        // Obtener datos
        String nombre = etNombreReceta.getText().toString().trim();
        String categoria = spinnerCategoria.getSelectedItem().toString();
        int personas = Integer.parseInt(etPersonas.getText().toString().trim());
        int tiempo = Integer.parseInt(etTiempo.getText().toString().trim());
        String ingredientes = etIngredientes.getText().toString().trim();
        String preparacion = etPreparacion.getText().toString().trim();

        // Obtener dificultad
        String dificultad = "";
        int selectedId = rgDificultad.getCheckedRadioButtonId();
        if (selectedId == R.id.rbFacil) {
            dificultad = "Fácil";
        } else if (selectedId == R.id.rbMedio) {
            dificultad = "Medio";
        } else if (selectedId == R.id.rbDificil) {
            dificultad = "Difícil";
        }

        // Obtener URL de imagen (si existe)
        String imagenUrl = "";
        if (imagenUri != null) {
            imagenUrl = imagenUri.toString();
        } else if (recetaActual != null) {
            imagenUrl = recetaActual.getImagenUrl();
        }

        if (modoEdicion != null && modoEdicion.equals("editar")) {
            // Actualizar receta existente
            recetaActual.setNombre(nombre);
            recetaActual.setCategoria(categoria);
            recetaActual.setPersonas(personas);
            recetaActual.setTiempo(tiempo);
            recetaActual.setDificultad(dificultad);
            recetaActual.setIngredientes(ingredientes);
            recetaActual.setPreparacion(preparacion);
            recetaActual.setImagenUrl(imagenUrl);

            boolean actualizado = databaseHelper.actualizarReceta(recetaActual);
            if (actualizado) {
                Toast.makeText(this, "Receta actualizada exitosamente", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error al actualizar la receta", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Crear nueva receta
            Receta nuevaReceta = new Receta(
                    0, nombre, categoria, personas, tiempo,
                    dificultad, ingredientes, preparacion, imagenUrl
            );

            long id = databaseHelper.insertarReceta(nuevaReceta);
            if (id > 0) {
                Toast.makeText(this, "Receta guardada exitosamente", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error al guardar la receta", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean validarCampos() {
        if (etNombreReceta.getText().toString().trim().isEmpty()) {
            etNombreReceta.setError("Ingrese el nombre de la receta");
            etNombreReceta.requestFocus();
            return false;
        }

        if (etPersonas.getText().toString().trim().isEmpty()) {
            etPersonas.setError("Ingrese el número de personas");
            etPersonas.requestFocus();
            return false;
        }

        if (etTiempo.getText().toString().trim().isEmpty()) {
            etTiempo.setError("Ingrese el tiempo de preparación");
            etTiempo.requestFocus();
            return false;
        }

        if (rgDificultad.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Seleccione la dificultad", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (etIngredientes.getText().toString().trim().isEmpty()) {
            etIngredientes.setError("Ingrese los ingredientes");
            etIngredientes.requestFocus();
            return false;
        }

        if (etPreparacion.getText().toString().trim().isEmpty()) {
            etPreparacion.setError("Ingrese los pasos de preparación");
            etPreparacion.requestFocus();
            return false;
        }

        return true;
    }

    private void confirmarEliminar() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Receta")
                .setMessage("¿Estás seguro de que deseas eliminar esta receta? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    boolean eliminado = databaseHelper.eliminarReceta(recetaActual.getId());
                    if (eliminado) {
                        Toast.makeText(this, "Receta eliminada exitosamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al eliminar la receta", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
}