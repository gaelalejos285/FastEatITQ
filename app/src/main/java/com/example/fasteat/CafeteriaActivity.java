package com.example.fasteat;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de la Cafetería que muestra la lista de órdenes activas enviadas por los alumnos.
 * Escucha los pedidos en tiempo real desde Firestore, ordenándolos del más reciente al más antiguo.
 */
public class CafeteriaActivity extends AppCompatActivity {

    private RecyclerView rvPedidosCafeteria;
    private PedidoAdapter pedidoAdapter;
    private List<Pedido> listaPedidos;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cafeteria);

        // Configurar el RecyclerView para listar las tarjetas de pedidos
        rvPedidosCafeteria = findViewById(R.id.rvPedidosCafeteria);
        rvPedidosCafeteria.setLayoutManager(new LinearLayoutManager(this));

        listaPedidos = new ArrayList<>();
        pedidoAdapter = new PedidoAdapter(listaPedidos);
        rvPedidosCafeteria.setAdapter(pedidoAdapter);

        db = FirebaseFirestore.getInstance();

        // Escuchar los pedidos en tiempo real desde Firestore ordenados por fecha descendente (más nuevos primero)
        db.collection("pedidos")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(CafeteriaActivity.this, "Error al cargar pedidos: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        listaPedidos.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Pedido pedido = doc.toObject(Pedido.class);
                            // Ocultar pedidos entregados de la lista de órdenes activas de la cafetería
                            if (pedido != null && !"ENTREGADO".equals(pedido.getEstado())) {
                                listaPedidos.add(pedido);
                            }
                        }
                        pedidoAdapter.notifyDataSetChanged();
                    }
                });
    }
}
