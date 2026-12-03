package com.example.autozen.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.model.Message;
import com.example.myloginscreen.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador para mostrar los mensajes en la bandeja de entrada del asesor.
 * Permite filtrar por texto y seleccionar mensajes con casillas.
 */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    // Lista original completa
    private List<Message> originalList;

    // Lista filtrada que se muestra
    private List<Message> filteredList;

    // Callback para notificar qué mensaje ha sido seleccionado
    private OnMessageSelectedListener listener;

    /**
     * Interfaz para comunicar el ID del mensaje seleccionado
     */
    public interface OnMessageSelectedListener {
        void onMessageSelected(int messageId);
    }

    /**
     * Constructor del adaptador
     * @param messages Lista inicial de mensajes
     * @param listener Callback para selección
     */
    public MessageAdapter(List<Message> messages, OnMessageSelectedListener listener) {
        this.originalList = new ArrayList<>(messages);
        this.filteredList = new ArrayList<>(messages);
        this.listener = listener;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = filteredList.get(position);

        holder.txtAsunto.setText(message.getAsunto());
        holder.txtEmailRemitente.setText(message.getEmail());
        holder.txtFechaMensaje.setText("Recibido: " + message.getFecha());

        // Icono según estado de lectura
        if (message.isLeido()) {
            holder.iconEstado.setImageResource(R.drawable.baseline_mark_email_read_24);
            holder.txtAsunto.setTypeface(null, android.graphics.Typeface.NORMAL);
            holder.txtAsunto.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.LeidoGray));
        } else {
            holder.iconEstado.setImageResource(R.drawable.baseline_mark_email_unread_24);
            holder.txtAsunto.setTypeface(null, android.graphics.Typeface.BOLD);
            holder.txtAsunto.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.Chocolate));
        }

        // Casilla de selección
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(message.isSeleccionado());
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            message.setSeleccionado(isChecked);
        });

        // Al clicar el item completo, abrir el mensaje
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMessageSelected(message.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView txtAsunto, txtEmailRemitente, txtFechaMensaje;
        ImageView iconEstado;
        CheckBox checkBox;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAsunto = itemView.findViewById(R.id.txtAsunto);
            txtEmailRemitente = itemView.findViewById(R.id.txtEmailRemitente);
            txtFechaMensaje = itemView.findViewById(R.id.txtFechaMensaje);
            iconEstado = itemView.findViewById(R.id.iconEstado);
            checkBox = itemView.findViewById(R.id.checkBoxSeleccion);
        }
    }

    public void updateList(List<Message> newMessages) {
        originalList.clear();
        originalList.addAll(newMessages);
        filter(""); // Mostrar todo
    }

    public void filter(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Message msg : originalList) {
                if (msg.getEmail().toLowerCase().contains(lowerQuery) ||
                        msg.getAsunto().toLowerCase().contains(lowerQuery) ||
                        msg.getFecha().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(msg);
                }
            }
        }
        notifyDataSetChanged();
    }
}
