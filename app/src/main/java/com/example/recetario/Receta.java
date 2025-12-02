package com.example.recetario;

import java.io.Serializable;

public class Receta implements Serializable {

    private int id;
    private String nombre;
    private String categoria;
    private int personas;
    private int tiempo;
    private String dificultad;
    private String ingredientes;
    private String preparacion;
    private String imagenUrl;

    // Constructor vacío
    public Receta() {
    }

    // Constructor completo
    public Receta(int id, String nombre, String categoria, int personas, int tiempo,
                  String dificultad, String ingredientes, String preparacion, String imagenUrl) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.personas = personas;
        this.tiempo = tiempo;
        this.dificultad = dificultad;
        this.ingredientes = ingredientes;
        this.preparacion = preparacion;
        this.imagenUrl = imagenUrl;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getPersonas() {
        return personas;
    }

    public void setPersonas(int personas) {
        this.personas = personas;
    }

    public int getTiempo() {
        return tiempo;
    }

    public void setTiempo(int tiempo) {
        this.tiempo = tiempo;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    public String getIngredientes() {
        return ingredientes;
    }

    public void setIngredientes(String ingredientes) {
        this.ingredientes = ingredientes;
    }

    public String getPreparacion() {
        return preparacion;
    }

    public void setPreparacion(String preparacion) {
        this.preparacion = preparacion;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    @Override
    public String toString() {
        return "Receta{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", categoria='" + categoria + '\'' +
                ", personas=" + personas +
                ", tiempo=" + tiempo +
                ", dificultad='" + dificultad + '\'' +
                '}';
    }
}
