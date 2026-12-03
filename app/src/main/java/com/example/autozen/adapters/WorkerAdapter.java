package com.example.autozen.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.model.Worker;
import com.example.myloginscreen.R;

import java.util.List;

/**
 * Adaptador para mostrar la lista de trabajadores en un RecyclerView.
 * Usa el layout item_worker.xml para cada fila y gestiona los eventos de editar/eliminar.
 */
public class WorkerAdapter extends RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder> {

    // Lista que se está mostrando actualmente (puede ser filtrada)
    private List<Worker> workerList;

    // Interfaz para comunicar las acciones de cada fila a la Activity
    private OnWorkerActionListener listener;

    /**
     * Listener para las acciones disponibles sobre un trabajador.
     * Esto permite que la Activity defina qué hacer cuando se pulse editar o eliminar.
     */
    public interface OnWorkerActionListener {
        void onEdit(Worker worker);    // Se invoca al pulsar el icono de lápiz
        void onDelete(Worker worker);  // Se invoca al pulsar el icono de X
    }

    public WorkerAdapter(List<Worker> workerList, OnWorkerActionListener listener) {
        this.workerList = workerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WorkerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflar el layout item_worker.xml para cada fila
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_worker, parent, false);
        return new WorkerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkerViewHolder holder, int position) {
        // Obtener el trabajador actual
        Worker worker = workerList.get(position);

        // Mostrar los campos visibles en la tarjeta
        holder.txtNombre.setText(worker.getNombre());
        holder.txtApellido.setText(worker.getApellidos());
        holder.txtEmail.setText(worker.getEmail());
        holder.txtRol.setText(worker.getRol());

        // Asignar listeners a los botones de acción
        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(worker);
        });

        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(worker);
        });
    }

    @Override
    public int getItemCount() {
        return workerList.size();
    }

    /**
     * Método para actualizar la lista mostrada con una filtrada.
     * Se llama desde la Activity al escribir en el buscador.
     */
    public void filterList(List<Worker> filteredList) {
        this.workerList = filteredList;
        notifyDataSetChanged(); // refresca la vista
    }

    /**
     * Clase interna ViewHolder: referencia a las vistas de cada fila
     */
    static class WorkerViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombre, txtApellido, txtEmail, txtRol;
        ImageButton btnEditar, btnEliminar;

        WorkerViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtNombre);
            txtApellido = itemView.findViewById(R.id.txtApellido);
            txtEmail = itemView.findViewById(R.id.txtEmail);
            txtRol = itemView.findViewById(R.id.txtRol);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}
