package com.example.autozen.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.model.Filial;
import com.example.myloginscreen.R;

import java.util.List;

/**
 * Adaptador para mostrar la lista de filiales en un RecyclerView.
 * Usa el layout item_filial.xml para cada fila y gestiona los eventos de editar/eliminar.
 */
public class FilialAdapter extends RecyclerView.Adapter<FilialAdapter.FilialViewHolder> {

    // Lista que se está mostrando actualmente (puede ser filtrada)
    private List<Filial> filialList;

    // Interfaz para comunicar las acciones de cada fila a la Activity
    private OnFilialActionListener listener;

    /**
     * Listener para las acciones disponibles sobre una filial.
     * Esto permite que la Activity defina qué hacer cuando se pulse editar o eliminar.
     */
    public interface OnFilialActionListener {
        void onEdit(Filial filial);    // Se invoca al pulsar el icono de lápiz
        void onDelete(Filial filial);  // Se invoca al pulsar el icono de X
    }

    /**
     * Constructor del adaptador
     * @param filialList Lista inicial de filiales
     * @param listener Implementación de la interfaz para manejar eventos
     */
    public FilialAdapter(List<Filial> filialList, OnFilialActionListener listener) {
        this.filialList = filialList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FilialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflar el layout item_filial.xml para cada fila
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_filial, parent, false);
        return new FilialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FilialViewHolder holder, int position) {
        // Obtener la filial actual
        Filial filial = filialList.get(position);

        // Mostrar los campos visibles en la tarjeta
        holder.txtNombre.setText(filial.getNombre());
        holder.txtCiudad.setText(filial.getCiudad());
        holder.txtTelefono.setText(filial.getTelefono());

        // Asignar listeners a los botones de acción
        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(filial);
        });

        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(filial);
        });
    }

    @Override
    public int getItemCount() {
        return filialList.size();
    }

    /**
     * Método para actualizar la lista mostrada con una filtrada.
     * Se llama desde la Activity al escribir en el buscador.
     */
    public void filterList(List<Filial> filteredList) {
        this.filialList = filteredList;
        notifyDataSetChanged(); // refresca la vista
    }

    /**
     * Clase interna ViewHolder: referencia a las vistas de cada fila
     */
    static class FilialViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombre, txtCiudad, txtTelefono;
        ImageButton btnEditar, btnEliminar;

        FilialViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtNombreFilial);
            txtCiudad = itemView.findViewById(R.id.txtCiudadFilial);
            txtTelefono = itemView.findViewById(R.id.txtTelefonoFilial);
            btnEditar = itemView.findViewById(R.id.btnEditarFilial);
            btnEliminar = itemView.findViewById(R.id.btnEliminarFilial);
        }
    }
}
