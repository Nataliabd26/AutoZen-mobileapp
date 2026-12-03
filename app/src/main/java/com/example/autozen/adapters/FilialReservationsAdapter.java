package com.example.autozen.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.model.Filial;
import com.example.myloginscreen.R;

import java.util.List;

/**
 * Adaptador para mostrar una lista de filiales en la pantalla de Gestión de Reservas.
 * - Muestra nombre y ciudad de la filial.
 * - No incluye iconos de edición/eliminación.
 * - Al pulsar sobre una filial, notifica al listener para que se abra el diálogo de reservas.
 */
public class FilialReservationsAdapter extends RecyclerView.Adapter<FilialReservationsAdapter.ViewHolder> {

    /**
     * Interfaz para manejar el click sobre una filial.
     */
    public interface OnFilialClickListener {
        void onFilialClick(Filial filial);
    }

    private final List<Filial> filiales;
    private final OnFilialClickListener listener;

    /**
     * Constructor del adaptador.
     *
     * @param filiales Lista de filiales a mostrar.
     * @param listener Listener para manejar el click sobre una filial.
     */
    public FilialReservationsAdapter(List<Filial> filiales, OnFilialClickListener listener) {
        this.filiales = filiales;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el layout de cada ítem (puedes crear uno específico o reutilizar uno simple)
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_filial_simple, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Filial filial = filiales.get(position);

        // Asignamos datos a las vistas
        holder.txtNombre.setText(filial.getNombre());
        holder.txtCiudad.setText(filial.getCiudad());

        // Click en toda la tarjeta
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFilialClick(filial);
            }
        });
    }

    @Override
    public int getItemCount() {
        return filiales != null ? filiales.size() : 0;
    }

    /**
     * ViewHolder que contiene las vistas de cada ítem de filial.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombre, txtCiudad;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtNombreFilial);
            txtCiudad = itemView.findViewById(R.id.txtCiudadFilial);
        }
    }
}
