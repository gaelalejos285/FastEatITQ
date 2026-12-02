package com.example.fasteat;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pantalla de espera del alumno para el seguimiento de su pedido en tiempo real.
 * Muestra el estatus actual del pedido con colores dinámicos, un resumen de productos solicitados
 * y la hora estimada de entrega calculada con base en el reloj del dispositivo y los minutos asignados por la cafetería.
 */
public class SeguimientoActivity extends AppCompatActivity {

    private TextView tvEstatus, tvTiempoEstimado, tvResumenProductos, tvTotalSeguimiento;
    private Button btnVolverInicio;
    private FirebaseFirestore db;
    private String idPedido;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seguimiento);

        // Vincular vistas de la interfaz XML
        tvEstatus = findViewById(R.id.tvEstatus);
        tvTiempoEstimado = findViewById(R.id.tvTiempoEstimado);
        tvResumenProductos = findViewById(R.id.tvResumenProductos);
        tvTotalSeguimiento = findViewById(R.id.tvTotalSeguimiento);
        btnVolverInicio = findViewById(R.id.btnVolverInicio);

        db = FirebaseFirestore.getInstance();

        // Obtener el ID del pedido enviado desde AlumnoActivity
        if (getIntent() != null) {
            idPedido = getIntent().getStringExtra("EXTRA_ID_PEDIDO");
        }

        if (idPedido == null || idPedido.isEmpty()) {
            Toast.makeText(this, "Error: ID de pedido no válido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnVolverInicio.setOnClickListener(v -> finish());

        // Escuchar cambios en tiempo real del documento del pedido en Firestore
        db.collection("pedidos").document(idPedido)
                .addSnapshotListener((documentSnapshot, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Error al escuchar el pedido: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Si el documento ya no existe, significa que fue entregado y eliminado por la cafetería
                    if (documentSnapshot == null || !documentSnapshot.exists()) {
                        Toast.makeText(this, "¡Tu pedido ha sido entregado y completado!", Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }

                    String estado = documentSnapshot.getString("estado");
                    Long tiempo = documentSnapshot.getLong("tiempoEstimadoMinutos");
                    Double total = documentSnapshot.getDouble("total");
                    String notas = documentSnapshot.getString("notas");

                    // Actualizar estatus visual y color según el estado del pedido
                    if (estado != null) {
                        tvEstatus.setText(estado);
                        if (estado.equals("ENTREGADO")) {
                            tvEstatus.setTextColor(Color.parseColor("#388E3C")); // Verde oscuro de entregado
                            tvTiempoEstimado.setText("¡Pedido entregado! Gracias por tu compra.");
                        } else if (estado.equals("LISTO")) {
                            tvEstatus.setTextColor(Color.parseColor("#4CAF50")); // Verde para listo
                            tvTiempoEstimado.setText("¡Listo! Tu pedido te espera en la barra.");
                        } else {
                            if (estado.equals("EN_PREPARACION")) {
                                tvEstatus.setTextColor(Color.parseColor("#2196F3")); // Azul para en preparación
                            } else {
                                tvEstatus.setTextColor(Color.parseColor("#FF9800")); // Naranja para pendiente
                            }

                            // Calcular la hora estimada de entrega basada en la hora del dispositivo y los minutos asignados
                            Long timestamp = documentSnapshot.getLong("timestamp");
                            long creationTime = (timestamp != null && timestamp > 0) ? timestamp : System.currentTimeMillis();
                            int minutosExtras = (tiempo != null && tiempo > 0) ? tiempo.intValue() : 15;

                            Calendar calendar = Calendar.getInstance();
                            calendar.setTimeInMillis(creationTime + (minutosExtras * 60L * 1000L));
                            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                            String horaEstimada = sdf.format(calendar.getTime());

                            tvTiempoEstimado.setText("Entrega aproximada: " + horaEstimada);
                        }
                    }

                    // Mostrar el monto total del pedido
                    if (total != null) {
                        tvTotalSeguimiento.setText(String.format("Total: $%.2f", total));
                    }

                    // Construir el resumen detallado de los productos solicitados
                    StringBuilder resumen = new StringBuilder();
                    List<Map<String, Object>> productos = (List<Map<String, Object>>) documentSnapshot.get("productos");
                    if (productos != null) {
                        for (Map<String, Object> prod : productos) {
                            String nombre = (String) prod.get("nombre");
                            Object cantObj = prod.get("cantidad");
                            Object precioObj = prod.get("precio");
                            int cantidad = cantObj != null ? ((Number) cantObj).intValue() : 0;
                            double precio = precioObj != null ? ((Number) precioObj).doubleValue() : 0.0;

                            if (cantidad > 0) {
                                resumen.append("• ").append(nombre)
                                        .append(" x").append(cantidad)
                                        .append(" ($").append(String.format("%.2f", precio * cantidad)).append(")\n");
                            }
                        }
                    }

                    if (notas != null && !notas.isEmpty()) {
                        resumen.append("\nNotas: ").append(notas);
                    }

                    tvResumenProductos.setText(resumen.toString());
                });
    }
}
