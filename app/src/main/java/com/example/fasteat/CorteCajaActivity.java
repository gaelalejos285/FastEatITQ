package com.example.fasteat;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pantalla para el Corte de Caja y Reporte de Ventas de la Cafetería.
 * Consulta todos los pedidos guardados con estatus "ENTREGADO" en Firestore
 * y calcula las ventas totales acumuladas, el conteo de ordenes y el desglose de productos vendidos.
 */
public class CorteCajaActivity extends AppCompatActivity {

    private TextView tvCorteTotalVenta, tvCorteTotalPedidos, tvDesgloseProductos;
    private Button btnVolverHub;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_corte_caja);

        tvCorteTotalVenta = findViewById(R.id.tvCorteTotalVenta);
        tvCorteTotalPedidos = findViewById(R.id.tvCorteTotalPedidos);
        tvDesgloseProductos = findViewById(R.id.tvDesgloseProductos);
        btnVolverHub = findViewById(R.id.btnVolverHub);

        db = FirebaseFirestore.getInstance();

        btnVolverHub.setOnClickListener(v -> finish());

        // Escuchar los pedidos entregados desde Firestore
        cargarReporteVentas();
    }

    private void cargarReporteVentas() {
        db.collection("pedidos")
                .whereEqualTo("estado", "ENTREGADO")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(CorteCajaActivity.this, "Error al cargar reporte: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value == null || value.isEmpty()) {
                        tvCorteTotalVenta.setText("$0.00");
                        tvCorteTotalPedidos.setText("0 pedidos");
                        tvDesgloseProductos.setText("Aún no hay pedidos entregados registrados para el corte.");
                        return;
                    }

                    double ventaTotal = 0.0;
                    int totalPedidos = value.size();
                    Map<String, Integer> conteoProductos = new HashMap<>();

                    for (QueryDocumentSnapshot doc : value) {
                        Double totalDoc = doc.getDouble("total");
                        if (totalDoc != null) {
                            ventaTotal += totalDoc;
                        }

                        List<Map<String, Object>> productos = (List<Map<String, Object>>) doc.get("productos");
                        if (productos != null) {
                            for (Map<String, Object> prod : productos) {
                                String nombre = (String) prod.get("nombre");
                                Object cantObj = prod.get("cantidad");
                                int cantidad = cantObj != null ? ((Number) cantObj).intValue() : 0;

                                if (nombre != null && cantidad > 0) {
                                    conteoProductos.put(nombre, conteoProductos.getOrDefault(nombre, 0) + cantidad);
                                }
                            }
                        }
                    }

                    // Actualizar métricas principales
                    tvCorteTotalVenta.setText(String.format("$%.2f", ventaTotal));
                    tvCorteTotalPedidos.setText(totalPedidos + (totalPedidos == 1 ? " pedido" : " pedidos"));

                    // Construir el desglose visual por productos
                    StringBuilder desglose = new StringBuilder();
                    for (Map.Entry<String, Integer> entry : conteoProductos.entrySet()) {
                        desglose.append("• ").append(entry.getKey())
                                .append(": ").append(entry.getValue()).append(" unidad(es) vendida(s)\n\n");
                    }

                    if (desglose.length() == 0) {
                        tvDesgloseProductos.setText("Sin detalle de productos individual.");
                    } else {
                        tvDesgloseProductos.setText(desglose.toString().trim());
                    }
                });
    }
}
