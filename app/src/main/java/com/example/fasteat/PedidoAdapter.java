package com.example.fasteat;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

/**
 * Adaptador para mostrar las tarjetas de órdenes en la vista de la Cafetería.
 * Gestiona la visualización de los datos del alumno, productos, tiempos estimados, estatus,
 * una calculadora interactiva de cambio en efectivo, botones para actualizar tiempos y estatus,
 * y la opción de entregar/eliminar el pedido completado.
 */
public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    private List<Pedido> listaPedidos;
    private FirebaseFirestore db;

    public PedidoAdapter(List<Pedido> listaPedidos) {
        this.listaPedidos = listaPedidos;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pedido_cafeteria, parent, false);
        return new PedidoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido pedido = listaPedidos.get(position);

        // Mostrar datos del alumno, total y tiempo estimado
        holder.tvAlumno.setText(pedido.getNombreAlumno() + " (" + pedido.getNumeroControl() + ")");
        holder.tvTotal.setText(String.format("Total: $%.2f", pedido.getTotal()));
        holder.tvTiempo.setText("Tiempo: " + pedido.getTiempoEstimadoMinutos() + " min");

        // Configurar color y texto del estatus del pedido
        String estado = pedido.getEstado();
        if (estado != null) {
            holder.tvEstatus.setText(estado);
            if (estado.equals("LISTO")) {
                holder.tvEstatus.setTextColor(Color.parseColor("#4CAF50")); // Verde
            } else if (estado.equals("EN_PREPARACION")) {
                holder.tvEstatus.setTextColor(Color.parseColor("#2196F3")); // Azul
            } else {
                holder.tvEstatus.setTextColor(Color.parseColor("#FF9800")); // Naranja
            }
        }

        // Construir el resumen de productos solicitados en el pedido
        StringBuilder resumenProductos = new StringBuilder();
        if (pedido.getProductos() != null) {
            for (Object prodObj : pedido.getProductos()) {
                if (prodObj instanceof Map) {
                    Map<String, Object> prod = (Map<String, Object>) prodObj;
                    String nombre = (String) prod.get("nombre");
                    Object cantObj = prod.get("cantidad");
                    int cantidad = cantObj != null ? ((Number) cantObj).intValue() : 0;
                    if (cantidad > 0) {
                        resumenProductos.append("• ").append(nombre).append(" x").append(cantidad).append("\n");
                    }
                } else if (prodObj instanceof Producto) {
                    Producto p = (Producto) prodObj;
                    if (p.getCantidad() > 0) {
                        resumenProductos.append("• ").append(p.getNombre()).append(" x").append(p.getCantidad()).append("\n");
                    }
                }
            }
        }
        holder.tvProductos.setText(resumenProductos.toString().trim());

        // Mostrar notas adicionales si existen
        if (pedido.getNotas() != null && !pedido.getNotas().trim().isEmpty()) {
            holder.tvNotas.setText("Notas: " + pedido.getNotas());
        } else {
            holder.tvNotas.setText("Sin notas");
        }

        // Botones para incrementar el tiempo estimado de entrega (+5 min y +10 min)
        holder.btnMas5Min.setOnClickListener(v -> {
            int nuevoTiempo = pedido.getTiempoEstimadoMinutos() + 5;
            actualizarTiempoFirebase(pedido.getIdPedido(), nuevoTiempo, v);
        });

        holder.btnMas10Min.setOnClickListener(v -> {
            int nuevoTiempo = pedido.getTiempoEstimadoMinutos() + 10;
            actualizarTiempoFirebase(pedido.getIdPedido(), nuevoTiempo, v);
        });

        // Botones para cambiar el estatus del pedido (Preparando o Listo)
        holder.btnPreparando.setOnClickListener(v -> {
            actualizarEstatusFirebase(pedido.getIdPedido(), "EN_PREPARACION", v);
        });

        holder.btnListo.setOnClickListener(v -> {
            actualizarEstatusFirebase(pedido.getIdPedido(), "LISTO", v);
        });

        // Botón calculadora de cambio en efectivo
        holder.btnCalcularCambio.setOnClickListener(v -> {
            String pagaStr = holder.etEfectivo.getText().toString().trim();
            if (pagaStr.isEmpty()) {
                Toast.makeText(v.getContext(), "Ingresa con cuánto paga el alumno", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                double pagaCon = Double.parseDouble(pagaStr);
                double totalPedido = pedido.getTotal();
                if (pagaCon < totalPedido) {
                    holder.tvCambioResultado.setText("¡Monto insuficiente!");
                    holder.tvCambioResultado.setTextColor(Color.parseColor("#D32F2F")); // Rojo de error
                } else {
                    double cambio = pagaCon - totalPedido;
                    holder.tvCambioResultado.setText("Cambio a entregar: $" + String.format("%.2f", cambio));
                    holder.tvCambioResultado.setTextColor(Color.parseColor("#4CAF50")); // Verde de éxito
                }
            } catch (NumberFormatException ex) {
                Toast.makeText(v.getContext(), "Monto no válido", Toast.LENGTH_SHORT).show();
            }
        });

        // Botón de pedido entregado (Elimina el pedido de Firestore al completarse)
        holder.btnEntregado.setOnClickListener(v -> {
            db.collection("pedidos").document(pedido.getIdPedido())
                    .delete()
                    .addOnSuccessListener(aVoid -> Toast.makeText(v.getContext(), "¡Pedido entregado y eliminado!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    /**
     * Actualiza el tiempo estimado en minutos en la base de datos Firestore.
     */
    private void actualizarTiempoFirebase(String idPedido, int tiempo, View v) {
        db.collection("pedidos").document(idPedido)
                .update("tiempoEstimadoMinutos", tiempo)
                .addOnSuccessListener(aVoid -> Toast.makeText(v.getContext(), "Tiempo actualizado", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    /**
     * Actualiza el estatus del pedido en la base de datos Firestore.
     */
    private void actualizarEstatusFirebase(String idPedido, String estado, View v) {
        db.collection("pedidos").document(idPedido)
                .update("estado", estado)
                .addOnSuccessListener(aVoid -> Toast.makeText(v.getContext(), "Estatus cambiado a " + estado, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public int getItemCount() {
        return listaPedidos.size();
    }

    public static class PedidoViewHolder extends RecyclerView.ViewHolder {
        TextView tvAlumno, tvEstatus, tvProductos, tvNotas, tvTotal, tvTiempo, tvCambioResultado;
        EditText etEfectivo;
        Button btnMas5Min, btnMas10Min, btnPreparando, btnListo, btnCalcularCambio, btnEntregado;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAlumno = itemView.findViewById(R.id.tvCafeteriaAlumno);
            tvEstatus = itemView.findViewById(R.id.tvCafeteriaEstatus);
            tvProductos = itemView.findViewById(R.id.tvCafeteriaProductos);
            tvNotas = itemView.findViewById(R.id.tvCafeteriaNotas);
            tvTotal = itemView.findViewById(R.id.tvCafeteriaTotal);
            tvTiempo = itemView.findViewById(R.id.tvCafeteriaTiempo);
            tvCambioResultado = itemView.findViewById(R.id.tvCambioResultado);
            etEfectivo = itemView.findViewById(R.id.etEfectivo);
            btnMas5Min = itemView.findViewById(R.id.btnMas5Min);
            btnMas10Min = itemView.findViewById(R.id.btnMas10Min);
            btnPreparando = itemView.findViewById(R.id.btnPreparando);
            btnListo = itemView.findViewById(R.id.btnListo);
            btnCalcularCambio = itemView.findViewById(R.id.btnCalcularCambio);
            btnEntregado = itemView.findViewById(R.id.btnEntregado);
        }
    }
}
