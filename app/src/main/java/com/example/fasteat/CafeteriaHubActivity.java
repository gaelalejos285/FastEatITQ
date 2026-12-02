package com.example.fasteat;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Panel principal (Hub) de la Cafetería.
 * Desde aquí el personal puede acceder a la lista de órdenes activas, gestionar el menú
 * y controlar el interruptor del radar GPS para activar o desactivar la validación de distancia del campus.
 */
public class CafeteriaHubActivity extends AppCompatActivity {

    private Button btnIrPedidos, btnIrMenu, btnCorteCaja, btnCerrarSesionCafeteria;
    private Switch switchRadarGPS;
    private FirebaseFirestore db;
    private boolean isUpdatingFromDb = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cafeteria_hub);

        // Vincular componentes visuales
        btnIrPedidos = findViewById(R.id.btnIrPedidos);
        btnIrMenu = findViewById(R.id.btnIrMenu);
        btnCorteCaja = findViewById(R.id.btnCorteCaja);
        btnCerrarSesionCafeteria = findViewById(R.id.btnCerrarSesionCafeteria);
        switchRadarGPS = findViewById(R.id.switchRadarGPS);

        db = FirebaseFirestore.getInstance();

        // Cargar el estado actual del radar GPS desde la configuración en Firestore
        db.collection("config").document("sistema")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Boolean activo = documentSnapshot.getBoolean("radar_activo");
                        if (activo != null) {
                            isUpdatingFromDb = true;
                            switchRadarGPS.setChecked(activo);
                            isUpdatingFromDb = false;
                        }
                    }
                });

        // Actualizar en Firestore el estado del radar cuando el administrador mueva el interruptor
        switchRadarGPS.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isUpdatingFromDb) return;

            Map<String, Object> data = new HashMap<>();
            data.put("radar_activo", isChecked);

            db.collection("config").document("sistema")
                    .set(data, SetOptions.merge())
                    .addOnSuccessListener(aVoid -> {
                        String msg = isChecked ? "Rango para pedidos habilitado (1 km)" : "Rango para pedidos deshabilitado (Libre)";
                        Toast.makeText(CafeteriaHubActivity.this, msg, Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(CafeteriaHubActivity.this, "Error al actualizar rango: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        // Navegar hacia la lista de pedidos activos de los alumnos
        btnIrPedidos.setOnClickListener(v -> {
            Intent intent = new Intent(CafeteriaHubActivity.this, CafeteriaActivity.class);
            startActivity(intent);
        });

        // Navegar hacia la gestión del menú (Admin)
        btnIrMenu.setOnClickListener(v -> {
            Intent intent = new Intent(CafeteriaHubActivity.this, CafeteriaMenuAdminActivity.class);
            startActivity(intent);
        });

        // Navegar hacia el Corte de Caja y Ventas
        btnCorteCaja.setOnClickListener(v -> {
            Intent intent = new Intent(CafeteriaHubActivity.this, CorteCajaActivity.class);
            startActivity(intent);
        });

        // Cerrar sesión y regresar a la pantalla anterior
        btnCerrarSesionCafeteria.setOnClickListener(v -> finish());
    }
}
