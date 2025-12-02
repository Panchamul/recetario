package com.example.recetario;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.recetario.R;


import java.util.ArrayList;
import java.util.List;

public class RecetasAdapter  extends RecyclerView.Adapter<RecetasAdapter.RecetaViewHolder>{

    private Context context;
    private List<Receta> listaRecetas;
    private List<Receta> listaRecetasFiltrada;
    private OnRecetaClickListener listener;

    // Interface para manejar clicks
    public interface OnRecetaClickListener {
        void onRecetaClick(Receta receta);
        void onEditarClick(Receta receta);
        void onEliminarClick(Receta receta);
        void onCompartirClick(Receta receta);
    }

    public RecetasAdapter(Context context, List<Receta> listaRecetas, OnRecetaClickListener listener) {
        this.context = context;
        this.listaRecetas = listaRecetas;
        this.listaRecetasFiltrada = new ArrayList<>(listaRecetas);
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecetaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_receta, parent, false);
        return new RecetaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecetaViewHolder holder, int position) {
        Receta receta = listaRecetasFiltrada.get(position);
        holder.bind(receta);
    }

    @Override
    public int getItemCount() {
        return listaRecetasFiltrada.size();
    }

    // Método para filtrar recetas
    public void filtrar(String texto) {
        listaRecetasFiltrada.clear();

        if (texto.isEmpty()) {
            listaRecetasFiltrada.addAll(listaRecetas);
        } else {
            texto = texto.toLowerCase();
            for (Receta receta : listaRecetas) {
                if (receta.getNombre().toLowerCase().contains(texto) ||
                        receta.getIngredientes().toLowerCase().contains(texto)) {
                    listaRecetasFiltrada.add(receta);
                }
            }
        }
        notifyDataSetChanged();
    }

    // Método para actualizar la lista completa
    public void actualizarLista(List<Receta> nuevaLista) {
        this.listaRecetas = nuevaLista;
        this.listaRecetasFiltrada = new ArrayList<>(nuevaLista);
        notifyDataSetChanged();
    }

    class RecetaViewHolder extends RecyclerView.ViewHolder {
        ImageView imgReceta;
        TextView tvNombreReceta, tvPersonas, tvTiempo, tvDificultad;
        ImageButton btnOpciones;
        CardView cardView;

        public RecetaViewHolder(@NonNull View itemView) {
            super(itemView);
            imgReceta = itemView.findViewById(R.id.imgReceta);
            tvNombreReceta = itemView.findViewById(R.id.tvNombreReceta);
            tvPersonas = itemView.findViewById(R.id.tvPersonas);
            tvTiempo = itemView.findViewById(R.id.tvTiempo);
            tvDificultad = itemView.findViewById(R.id.tvDificultad);
            btnOpciones = itemView.findViewById(R.id.btnOpciones);
            cardView = (CardView) itemView;
        }

        public void bind(final Receta receta) {
            // Configurar datos
            tvNombreReceta.setText(receta.getNombre());
            tvPersonas.setText(String.valueOf(receta.getPersonas()));
            tvTiempo.setText(receta.getTiempo() + " min");
            tvDificultad.setText(receta.getDificultad());

            // Cargar imagen
            if (receta.getImagenUrl() != null && !receta.getImagenUrl().isEmpty()) {
                Glide.with(context)
                        .load(receta.getImagenUrl())
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .into(imgReceta);
            } else {
                imgReceta.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            // Color de dificultad
            switch (receta.getDificultad().toLowerCase()) {
                case "fácil":
                    tvDificultad.setTextColor(context.getResources().getColor(android.R.color.holo_green_light));
                    break;
                case "medio":
                    tvDificultad.setTextColor(context.getResources().getColor(android.R.color.holo_orange_light));
                    break;
                case "difícil":
                    tvDificultad.setTextColor(context.getResources().getColor(android.R.color.holo_red_light));
                    break;
                default:
                    tvDificultad.setTextColor(context.getResources().getColor(android.R.color.white));
                    break;
            }

            // Click en la card completa
            cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onRecetaClick(receta);
                    }
                }
            });

            // Click en el botón de opciones
            btnOpciones.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mostrarMenuOpciones(v, receta);
                }
            });
        }

        private void mostrarMenuOpciones(View view, final Receta receta) {
            PopupMenu popupMenu = new PopupMenu(context, view);
            popupMenu.inflate(R.menu.menu_opciones_receta);

            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    int id = item.getItemId();

                    if (id == R.id.menu_editar) {
                        if (listener != null) {
                            listener.onEditarClick(receta);
                        }
                        return true;
                    } else if (id == R.id.menu_compartir) {
                        if (listener != null) {
                            listener.onCompartirClick(receta);
                        }
                        return true;
                    } else if (id == R.id.menu_eliminar) {
                        if (listener != null) {
                            listener.onEliminarClick(receta);
                        }
                        return true;
                    }
                    return false;
                }
            });

            popupMenu.show();
        }
    }
}
