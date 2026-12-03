package com.example.autozen.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.Vehicle;
import com.example.autozen.repository.FavoriteRepository;
import com.example.myloginscreen.R;

import java.util.List;

/**
 * Adaptador personalizado que muestra vehículos en RecyclerView.
 * Permite marcar/desmarcar favoritos y mostrar estado de reservas.
 */
public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder> {

    private Context context;
    private List<Vehicle> vehicleList;

    public VehicleAdapter(Context context, List<Vehicle> vehicleList) {
        this.context = context;
        this.vehicleList = vehicleList;
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.card_vehicle, parent, false);
        return new VehicleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        Vehicle vehicle = vehicleList.get(position);

        // Información textual del vehículo
        holder.txtMarcaModelo.setText(vehicle.getMarca() + " " + vehicle.getModelo());
        holder.txtCiudadPrecio.setText(vehicle.getCiudad() + " | " + vehicle.getPrecio() + " €/día");

        // Construcción dinámica de la URL completa para cargar la imagen
        String imageUrl = vehicle.getImagenRuta().startsWith("http")
                ? vehicle.getImagenRuta()
                : WebService.RAIZ + "AutoZen/vehicles_images/" + vehicle.getImagenRuta();

        Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.car)
                .error(R.drawable.car)
                .into(holder.imgVehiculo);

        // Icono inicial del botón favorito
        holder.btnFavorito.setImageResource(
                vehicle.isFavorito()
                        ? R.drawable.baseline_favorite_24
                        : R.drawable.baseline_favorite_border_24
        );

        // Evento al hacer clic en el icono de favorito
        holder.btnFavorito.setOnClickListener(v -> {
            SharedPreferences prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            int usuarioID = prefs.getInt("usuarioID", -1);
            if (usuarioID == -1) return;

            boolean nuevoEstado = !vehicle.isFavorito();
            vehicle.setFavorito(nuevoEstado);

            // Actualizamos el icono inmediatamente
            holder.btnFavorito.setImageResource(
                    nuevoEstado ? R.drawable.baseline_favorite_24
                            : R.drawable.baseline_favorite_border_24
            );

            // Persistencia en la base de datos
            if (nuevoEstado) {
                FavoriteRepository.addFavorite(context, usuarioID, vehicle.getId());
            } else {
                FavoriteRepository.removeFavorite(context, usuarioID, vehicle.getId());
            }

            // El icono se actualiza manualmente
        });

        // Mostrar etiqueta "Reservado"
        holder.txtReservado.setVisibility(vehicle.isReservado() ? View.VISIBLE : View.GONE);

        // Acción al hacer clic en la tarjeta
        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, com.example.autozen.activities.VehicleDetailActivity.class);
            intent.putExtra("vehiculo", vehicle);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return vehicleList.size();
    }

    public static class VehicleViewHolder extends RecyclerView.ViewHolder {
        ImageView imgVehiculo;
        TextView txtMarcaModelo, txtCiudadPrecio, txtReservado;
        ImageButton btnFavorito;

        public VehicleViewHolder(@NonNull View itemView) {
            super(itemView);
            imgVehiculo = itemView.findViewById(R.id.imgVehiculo);
            txtMarcaModelo = itemView.findViewById(R.id.txtMarcaModelo);
            txtCiudadPrecio = itemView.findViewById(R.id.txtCiudadPrecio);
            txtReservado = itemView.findViewById(R.id.txtReservado);
            btnFavorito = itemView.findViewById(R.id.btnFavorito);
        }
    }
}
