package com.example.autozen.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.autozen.model.Reservation;
import com.example.myloginscreen.R;

import java.util.List;

/**
 * Adaptador para mostrar reservas en modo solo lectura (Gestión de Reservas).
 * - Muestra imagen del vehículo, datos del usuario y fechas.
 * - Sin botones de acción.
 */
public class ReservationViewAdapter extends RecyclerView.Adapter<ReservationViewAdapter.ViewHolder> {

    private final Context context;
    private final List<Reservation> reservas;

    public ReservationViewAdapter(Context context, List<Reservation> reservas) {
        this.context = context;
        this.reservas = reservas;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.reservation_card_view, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation r = reservas.get(position);

        holder.txtMarcaModelo.setText(r.getMarcaModelo());
        holder.txtUsuario.setText(r.getUsuarioEmail());
        holder.txtFechas.setText(r.getResumenFechas());

        Glide.with(context)
                .load(r.getImagenUrl())
                .placeholder(R.drawable.car)
                .error(R.drawable.car)
                .into(holder.imgVehiculo);
    }

    @Override
    public int getItemCount() {
        return reservas != null ? reservas.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtMarcaModelo, txtUsuario, txtFechas;
        ImageView imgVehiculo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMarcaModelo = itemView.findViewById(R.id.txtMarcaModelo);
            txtUsuario = itemView.findViewById(R.id.txtUsuarioReserva);
            txtFechas = itemView.findViewById(R.id.txtFechasReserva);
            imgVehiculo = itemView.findViewById(R.id.imgVehiculoReserva);
        }
    }
}
