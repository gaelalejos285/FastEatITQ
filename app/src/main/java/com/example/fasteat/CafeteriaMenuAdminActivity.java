package com.example.fasteat;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de administración del menú de la cafetería.
 * Permite gestionar el stock, precios y disponibilidad de los platillos,
 * además de sembrar productos iniciales si el catálogo está vacío y agregar nuevos platillos mediante un diálogo.
 */
public class CafeteriaMenuAdminActivity extends AppCompatActivity {

    private RecyclerView rvAdminMenu;
    private AdminMenuAdapter adminMenuAdapter;
    private List<Producto> listaProductos;
    private Button btnAgregarPlatillo;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cafeteria_menu_admin);

        // Configurar RecyclerView y Adaptador de administración
        rvAdminMenu = findViewById(R.id.rvAdminMenu);
        rvAdminMenu.setLayoutManager(new LinearLayoutManager(this));

        listaProductos = new ArrayList<>();
        adminMenuAdapter = new AdminMenuAdapter(listaProductos);
        rvAdminMenu.setAdapter(adminMenuAdapter);

        btnAgregarPlatillo = findViewById(R.id.btnAgregarPlatillo);
        db = FirebaseFirestore.getInstance();

        // Cargar el menú desde Firestore en tiempo real para reflejar cambios al instante
        db.collection("menu_items")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error al cargar menú: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        listaProductos.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Producto p = doc.toObject(Producto.class);
                            listaProductos.add(p);
                        }

                        // Si el catálogo está completamente vacío, sembrar productos iniciales por defecto
                        if (listaProductos.isEmpty()) {
                            sembrarProductosIniciales();
                        } else {
                            adminMenuAdapter.notifyDataSetChanged();
                        }
                    }
                });

        // Botón para mostrar diálogo y agregar un nuevo platillo al menú
        btnAgregarPlatillo.setOnClickListener(v -> mostrarDialogoAgregarPlatillo());
    }

    /**
     * Inserta un conjunto de productos iniciales predeterminados en Firestore.
     */
    private void sembrarProductosIniciales() {
        agregarProductoInicial(new Producto("1", "Torta de Jamón", "Pan con jamón, queso y verdura", 35.0, 0, true));
        agregarProductoInicial(new Producto("2", "Chilaquiles sencillos", "Verdes o rojos con crema y queso", 45.0, 0, true));
        agregarProductoInicial(new Producto("3", "Café Americano", "Café de grano 250ml", 20.0, 0, true));
        agregarProductoInicial(new Producto("4", "Molletes (2 piezas)", "Con frijoles, queso fundido y pico de gallo", 30.0, 0, true));
        agregarProductoInicial(new Producto("5", "Agua Embotellada", "600ml", 15.0, 0, true));
    }

    private void agregarProductoInicial(Producto p) {
        db.collection("menu_items").document(p.getId()).set(p);
    }

    /**
     * Muestra un diálogo flotante con campos de texto para capturar el nombre, descripción y precio de un nuevo platillo.
     */
    private void mostrarDialogoAgregarPlatillo() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nuevo Platillo");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre del platillo");
        layout.addView(etNombre);

        final EditText etDesc = new EditText(this);
        etDesc.setHint("Descripción");
        layout.addView(etDesc);

        final EditText etPrecio = new EditText(this);
        etPrecio.setHint("Precio");
        etPrecio.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etPrecio);

        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = etNombre.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String precioStr = etPrecio.getText().toString().trim();

            if (nombre.isEmpty() || precioStr.isEmpty()) {
                Toast.makeText(this, "Nombre y precio son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double precio = Double.parseDouble(precioStr);
                String id = db.collection("menu_items").document().getId();
                Producto nuevo = new Producto(id, nombre, desc, precio, 0, true);

                // Guardar el nuevo platillo en Firestore
                db.collection("menu_items").document(id).set(nuevo)
                        .addOnSuccessListener(aVoid -> Toast.makeText(this, "Platillo agregado", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Precio no válido", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}
