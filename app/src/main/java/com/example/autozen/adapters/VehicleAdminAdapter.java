package com.example.autozen.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.autozen.model.Vehicle;
import com.example.myloginscreen.R;

import java.util.List;

/**
 * Adaptador para mostrar la lista de vehículos en el panel de administración.
 * - Usa un layout basado en card_vehicle pero con iconos de editar y eliminar.
 * - Carga imágenes desde URL usando Glide.
 * - Permite filtrar la lista.
 */
public class VehicleAdminAdapter extends RecyclerView.Adapter<VehicleAdminAdapter.VehicleViewHolder> {

    // Lista que se está mostrando actualmente (puede ser filtrada)
    private List<Vehicle> vehicleList;

    // Interfaz para comunicar acciones de cada tarjeta a la Activity
    private OnVehicleActionListener listener;

    /**
     * Interfaz para manejar acciones sobre un vehículo.
     * La Activity que use este adaptador debe implementarla.
     */
    public interface OnVehicleActionListener {
        void onEdit(Vehicle vehicle);
        void onDelete(Vehicle vehicle);
    }

    /**
     * Constructor del adaptador.
     * @param vehicleList Lista inicial de vehículos.
     * @param listener Implementación de la interfaz para manejar eventos.
     */
    public VehicleAdminAdapter(List<Vehicle> vehicleList, OnVehicleActionListener listener) {
        this.vehicleList = vehicleList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflar el layout de cada tarjeta de vehículo (versión admin)
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.card_vehicle_admin, parent, false);
        return new VehicleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        Vehicle vehicle = vehicleList.get(position);

        // Texto: Marca + Modelo
        holder.txtMarcaModelo.setText(vehicle.getMarca() + " " + vehicle.getModelo());

        // Texto: Ciudad + Precio/día
        holder.txtCiudadPrecio.setText(vehicle.getCiudad() + " | " + vehicle.getPrecio() + " €/día");

        // Cargar imagen con Glide
        Glide.with(holder.itemView.getContext())
                .load(vehicle.getImagenRuta())
                .placeholder(R.drawable.car) // Imagen por defecto mientras carga
                .error(R.drawable.car)       // Imagen si falla la carga
                .into(holder.imgVehiculo);

        // Mostrar etiqueta "Reservado" si aplica
        holder.txtReservado.setVisibility(vehicle.isReservado() ? View.VISIBLE : View.GONE);

        // Acción editar
        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(vehicle);
        });

        // Acción eliminar
        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(vehicle);
        });
    }

    @Override
    public int getItemCount() {
        return vehicleList.size();
    }

    /**
     * Método para actualizar la lista mostrada con una filtrada.
     * @param filteredList Lista filtrada de vehículos.
     */
    public void filterList(List<Vehicle> filteredList) {
        this.vehicleList = filteredList;
        notifyDataSetChanged();
    }

    /**
     * ViewHolder: referencia a las vistas de cada tarjeta.
     */
    static class VehicleViewHolder extends RecyclerView.ViewHolder {
        ImageView imgVehiculo;
        TextView txtMarcaModelo, txtCiudadPrecio, txtReservado;
        ImageButton btnEditar, btnEliminar;

        VehicleViewHolder(@NonNull View itemView) {
            super(itemView);
            imgVehiculo = itemView.findViewById(R.id.imgVehiculo);
            txtMarcaModelo = itemView.findViewById(R.id.txtMarcaModelo);
            txtCiudadPrecio = itemView.findViewById(R.id.txtCiudadPrecio);
            txtReservado = itemView.findViewById(R.id.txtReservado);
            btnEditar = itemView.findViewById(R.id.btnEditarVehiculo);
            btnEliminar = itemView.findViewById(R.id.btnEliminarVehiculo);
        }
    }
}
