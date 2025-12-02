package com.example.recetario;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
public class DatabaseHelper extends SQLiteOpenHelper {

    // Nombre y versión de la base de datos
    private static final String DATABASE_NAME = "RecetasDB";
    private static final int DATABASE_VERSION = 1;

    // Nombre de la tabla
    private static final String TABLE_RECETAS = "recetas";

    // Columnas de la tabla
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NOMBRE = "nombre";
    private static final String COLUMN_CATEGORIA = "categoria";
    private static final String COLUMN_PERSONAS = "personas";
    private static final String COLUMN_TIEMPO = "tiempo";
    private static final String COLUMN_DIFICULTAD = "dificultad";
    private static final String COLUMN_INGREDIENTES = "ingredientes";
    private static final String COLUMN_PREPARACION = "preparacion";
    private static final String COLUMN_IMAGEN_URL = "imagen_url";

    // Query de creación de tabla
    private static final String CREATE_TABLE_RECETAS =
            "CREATE TABLE " + TABLE_RECETAS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NOMBRE + " TEXT NOT NULL, " +
                    COLUMN_CATEGORIA + " TEXT NOT NULL, " +
                    COLUMN_PERSONAS + " INTEGER NOT NULL, " +
                    COLUMN_TIEMPO + " INTEGER NOT NULL, " +
                    COLUMN_DIFICULTAD + " TEXT NOT NULL, " +
                    COLUMN_INGREDIENTES + " TEXT NOT NULL, " +
                    COLUMN_PREPARACION + " TEXT NOT NULL, " +
                    COLUMN_IMAGEN_URL + " TEXT" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_RECETAS);
        insertarRecetasEjemplo(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECETAS);
        onCreate(db);
    }

    // Método para insertar recetas de ejemplo
    private void insertarRecetasEjemplo(SQLiteDatabase db) {
        // Receta ejemplo 1
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE, "Coliflor al Horno Asada con Salsa BBQ");
        values.put(COLUMN_CATEGORIA, "Platos Fuertes");
        values.put(COLUMN_PERSONAS, 4);
        values.put(COLUMN_TIEMPO, 45);
        values.put(COLUMN_DIFICULTAD, "Fácil");
        values.put(COLUMN_INGREDIENTES, "1 coliflor entera\n4 cdas aceite de oliva\nSal Rosada del Himalaya\nMix de pimientos al gusto\nUna botella de salsa BBQ\n1 cucharada de sésamo tostado\nHojas de cilantro");
        values.put(COLUMN_PREPARACION, "1. Cortar la coliflor en rodajas de 3cm de ancho, con cuidado de que no se desarme.\n2. Poner los trozos de coliflor sobre una fuente apta para horno y pintar por ambos lados con aceite de oliva.\n3. Espolvorear con sal y pimienta al gusto.\n4. Hornear a 200°C durante 25-30 minutos.\n5. Retirar del horno y pintar con salsa BBQ.\n6. Volver al horno por 10 minutos más.\n7. Decorar con sésamo y cilantro fresco.");
        values.put(COLUMN_IMAGEN_URL, "");
        db.insert(TABLE_RECETAS, null, values);

        // Receta ejemplo 2
        values = new ContentValues();
        values.put(COLUMN_NOMBRE, "Ensalada Caprese");
        values.put(COLUMN_CATEGORIA, "Ensaladas");
        values.put(COLUMN_PERSONAS, 2);
        values.put(COLUMN_TIEMPO, 15);
        values.put(COLUMN_DIFICULTAD, "Fácil");
        values.put(COLUMN_INGREDIENTES, "3 tomates grandes\n200g queso mozzarella\nHojas de albahaca fresca\nAceite de oliva extra virgen\nSal y pimienta\nVinagre balsámico");
        values.put(COLUMN_PREPARACION, "1. Cortar los tomates y el queso en rodajas del mismo grosor.\n2. Intercalar rodajas de tomate y queso en un plato.\n3. Colocar hojas de albahaca entre las rodajas.\n4. Rociar con aceite de oliva y vinagre balsámico.\n5. Sazonar con sal y pimienta al gusto.\n6. Servir inmediatamente.");
        values.put(COLUMN_IMAGEN_URL, "");
        db.insert(TABLE_RECETAS, null, values);

        // Receta ejemplo 3
        values = new ContentValues();
        values.put(COLUMN_NOMBRE, "Quesadilla");
        values.put(COLUMN_CATEGORIA, "Bebidas");
        values.put(COLUMN_PERSONAS, 1);
        values.put(COLUMN_TIEMPO, 5);
        values.put(COLUMN_DIFICULTAD, "Fácil");
        values.put(COLUMN_INGREDIENTES, "2 tazas de fresas frescas\n1 taza de leche\n2 bolas de helado de vainilla\n2 cdas de azúcar\nHielo al gusto");
        values.put(COLUMN_PREPARACION, "1. Lavar y cortar las fresas.\n2. Colocar todos los ingredientes en la licuadora.\n3. Licuar hasta obtener una mezcla homogénea.\n4. Servir en un vaso alto.\n5. Decorar con una fresa en el borde.");
        values.put(COLUMN_IMAGEN_URL, "");
        db.insert(TABLE_RECETAS, null, values);
    }

    // Insertar nueva receta
    public long insertarReceta(Receta receta) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOMBRE, receta.getNombre());
        values.put(COLUMN_CATEGORIA, receta.getCategoria());
        values.put(COLUMN_PERSONAS, receta.getPersonas());
        values.put(COLUMN_TIEMPO, receta.getTiempo());
        values.put(COLUMN_DIFICULTAD, receta.getDificultad());
        values.put(COLUMN_INGREDIENTES, receta.getIngredientes());
        values.put(COLUMN_PREPARACION, receta.getPreparacion());
        values.put(COLUMN_IMAGEN_URL, receta.getImagenUrl());

        long id = db.insert(TABLE_RECETAS, null, values);
        db.close();
        return id;
    }

    // Obtener todas las recetas
    public List<Receta> obtenerTodasLasRecetas() {
        List<Receta> listaRecetas = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_RECETAS + " ORDER BY " + COLUMN_NOMBRE;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Receta receta = new Receta();
                receta.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                receta.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)));
                receta.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORIA)));
                receta.setPersonas(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PERSONAS)));
                receta.setTiempo(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TIEMPO)));
                receta.setDificultad(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFICULTAD)));
                receta.setIngredientes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INGREDIENTES)));
                receta.setPreparacion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PREPARACION)));
                receta.setImagenUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGEN_URL)));

                listaRecetas.add(receta);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listaRecetas;
    }

    // Obtener recetas por categoría
    public List<Receta> obtenerRecetasPorCategoria(String categoria) {
        List<Receta> listaRecetas = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_RECETAS +
                " WHERE " + COLUMN_CATEGORIA + " = ? ORDER BY " + COLUMN_NOMBRE;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{categoria});

        if (cursor.moveToFirst()) {
            do {
                Receta receta = new Receta();
                receta.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                receta.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)));
                receta.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORIA)));
                receta.setPersonas(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PERSONAS)));
                receta.setTiempo(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TIEMPO)));
                receta.setDificultad(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFICULTAD)));
                receta.setIngredientes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INGREDIENTES)));
                receta.setPreparacion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PREPARACION)));
                receta.setImagenUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGEN_URL)));

                listaRecetas.add(receta);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listaRecetas;
    }

    // Obtener una receta por ID
    public Receta obtenerRecetaPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECETAS, null,
                COLUMN_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null);

        Receta receta = null;
        if (cursor != null && cursor.moveToFirst()) {
            receta = new Receta();
            receta.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            receta.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)));
            receta.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORIA)));
            receta.setPersonas(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PERSONAS)));
            receta.setTiempo(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TIEMPO)));
            receta.setDificultad(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFICULTAD)));
            receta.setIngredientes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INGREDIENTES)));
            receta.setPreparacion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PREPARACION)));
            receta.setImagenUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGEN_URL)));
            cursor.close();
        }

        db.close();
        return receta;
    }

    // Actualizar receta
    public boolean actualizarReceta(Receta receta) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOMBRE, receta.getNombre());
        values.put(COLUMN_CATEGORIA, receta.getCategoria());
        values.put(COLUMN_PERSONAS, receta.getPersonas());
        values.put(COLUMN_TIEMPO, receta.getTiempo());
        values.put(COLUMN_DIFICULTAD, receta.getDificultad());
        values.put(COLUMN_INGREDIENTES, receta.getIngredientes());
        values.put(COLUMN_PREPARACION, receta.getPreparacion());
        values.put(COLUMN_IMAGEN_URL, receta.getImagenUrl());

        int rowsAffected = db.update(TABLE_RECETAS, values,
                COLUMN_ID + " = ?", new String[]{String.valueOf(receta.getId())});

        db.close();
        return rowsAffected > 0;
    }

    // Eliminar receta
    public boolean eliminarReceta(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_RECETAS,
                COLUMN_ID + " = ?", new String[]{String.valueOf(id)});

        db.close();
        return rowsDeleted > 0;
    }

    // Contar recetas por categoría
    public int contarRecetasPorCategoria(String categoria) {
        String query = "SELECT COUNT(*) FROM " + TABLE_RECETAS +
                " WHERE " + COLUMN_CATEGORIA + " = ?";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{categoria});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }
}
