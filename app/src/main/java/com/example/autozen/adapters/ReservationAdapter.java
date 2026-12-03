package com.example.autozen.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.autozen.model.Reservation;
import com.example.autozen.repository.ReservationRepository;
import com.example.autozen.fragments.UpdateReservationFragment;
import com.example.myloginscreen.R;

import java.util.List;

/**
 * Adaptador personalizado para mostrar la lista de reservas del usuario en un RecyclerView.
 * Cada tarjeta incluye imagen del vehículo, nombre, fechas y botones para cancelar o modificar.
 * Si en el futuro se añade estado de cancelación, se mostrará un mensaje en lugar de los botones.
 */
public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    private final Context context;
    private final List<Reservation> reservas;

    /**
     * Constructor del adaptador, recibe el contexto y la lista de reservas.
     *
     * @param context  contexto de la Activity o Fragment
     * @param reservas lista de objetos Reservation a mostrar
     */
    public ReservationAdapter(Context context, List<Reservation> reservas) {
        this.context = context;
        this.reservas = reservas;
    }

    /**
     * Infla el layout personalizado para cada ítem de la lista (versión compacta).
     */
    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.reservation_card, parent, false);
        return new ReservationViewHolder(view);
    }

    /**
     * Asigna los datos de cada reserva a la tarjeta correspondiente.
     */
    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        Reservation r = reservas.get(position);

        if (r != null) {
            // Mostrar nombre del vehículo reservado
            holder.txtMarcaModelo.setText(r.getMarcaModelo());

            // Mostrar fechas formateadas
            holder.txtFechas.setText(r.getResumenFechas());

            // Cargar imagen desde la URL con Glide
            Glide.with(context)
                    .load(r.getImagenUrl())
                    .placeholder(R.drawable.car)
                    .error(R.drawable.car)
                    .into(holder.imgVehiculo);

            // Botón modificar que abre un diálogo de edición
            holder.btnModificar.setOnClickListener(v -> {
                if (context instanceof AppCompatActivity) {
                    UpdateReservationFragment fragment = new UpdateReservationFragment();
                    fragment.setReserva(r);
                    fragment.setCallback(new ReservationRepository.UpdateCallback() {
                        @Override
                        public void onSuccess(Reservation actualizada) {
                            if (actualizada != null) {
                                int pos = holder.getAdapterPosition();
                                if (pos != RecyclerView.NO_POSITION) {
                                    reservas.set(pos, actualizada);
                                    notifyItemChanged(pos);
                                }
                            }
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(context, "Error al modificar reserva: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                    fragment.show(((AppCompatActivity) context).getSupportFragmentManager(), "ModificarReserva");
                } else {
                    Toast.makeText(context, "Error: contexto inválido para mostrar el diálogo", Toast.LENGTH_SHORT).show();
                }
            });

            //  Botón cancelar con confirmación
            holder.btnCancelar.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("Cancelar reserva")
                        .setMessage("¿Estás segura de que deseas cancelar esta reserva?")
                        .setPositiveButton("Sí", (dialog, which) -> {
                            ReservationRepository.deleteReservation(context, r.getId(), new ReservationRepository.DeleteCallback() {
                                @Override
                                public void onSuccess() {
                                    Toast.makeText(context, "Reserva cancelada correctamente", Toast.LENGTH_SHORT).show();
                                    int pos = holder.getAdapterPosition();
                                    if (pos != RecyclerView.NO_POSITION) {
                                        reservas.remove(pos);
                                        notifyItemRemoved(pos);
                                        notifyItemRangeChanged(pos, reservas.size());
                                    }
                                }

                                @Override
                                public void onError(String error) {
                                    Toast.makeText(context, "Error al cancelar reserva: " + error, Toast.LENGTH_LONG).show();
                                }
                            });
                        })
                        .setNegativeButton("No", null)
                        .show();
            });

        } else {
            //  Si no hay datos válidos, usar placeholders
            holder.txtMarcaModelo.setText("Vehículo no disponible");
            holder.txtFechas.setText("Fechas no disponibles");
            Glide.with(context)
                    .load(R.drawable.car)
                    .into(holder.imgVehiculo);
        }
    }

    /**
     * Devuelve el número total de elementos en la lista.
     */
    @Override
    public int getItemCount() {
        return (reservas != null) ? reservas.size() : 0;
    }

    /**
     * ViewHolder que representa los componentes visuales de cada tarjeta.
     */
    public static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView txtMarcaModelo, txtFechas;
        ImageView imgVehiculo;
        ImageButton btnModificar, btnCancelar;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMarcaModelo = itemView.findViewById(R.id.txtMarcaModelo);
            txtFechas = itemView.findViewById(R.id.txtFechasReserva);
            imgVehiculo = itemView.findViewById(R.id.imgVehiculoReserva);
            btnModificar = itemView.findViewById(R.id.btnModificarReserva);
            btnCancelar = itemView.findViewById(R.id.btnCancelarReserva);
        }
    }
}
