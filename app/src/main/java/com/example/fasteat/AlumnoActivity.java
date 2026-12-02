package com.example.fasteat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla principal del Alumno.
 * Permite visualizar el menú de la cafetería en tiempo real, calcular totales al seleccionar platillos,
 * validar la ubicación GPS (Geofencing de 1 km desde el ITQ Plantel Centro si el radar está activo)
 * y enviar el pedido directamente a Firebase Firestore.
 */
public class

AlumnoActivity extends AppCompatActivity {

    private TextView tvDatosAlumno, tvTotal;
    private RecyclerView rvProductos;
    private EditText etNotas;
    private Button btnEnviarPedido;

    private List<Producto> listaProductos;
    private ProductoAdapter adapter;
    private String nombreAlumno, numeroControl;
    private double totalAcumulado = 0.0;

    private FirebaseFirestore db;
    private FusedLocationProviderClient fusedLocationClient;

    // Coordenadas del campus (ITQ Plantel Centro - Querétaro) y radio máximo permitido (1 km)
    private static final double CAMPUS_LAT = 20.5888;
    private static final double CAMPUS_LNG = -100.3899;
    private static final float MAX_DISTANCE_METERS = 1000f; // 1 km
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alumno);

        // Inicializar la base de datos Firestore y el cliente de ubicación de Google Play Services
        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Vincular componentes de la interfaz XML
        tvDatosAlumno = findViewById(R.id.tvDatosAlumno);
        rvProductos = findViewById(R.id.rvProductos);
        etNotas = findViewById(R.id.etNotas);
        tvTotal = findViewById(R.id.tvTotal);
        btnEnviarPedido = findViewById(R.id.btnEnviarPedido);

        // Obtener los datos del alumno pasados desde MainActivity
        if (getIntent() != null) {
            nombreAlumno = getIntent().getStringExtra("EXTRA_NOMBRE");
            numeroControl = getIntent().getStringExtra("EXTRA_NCONTROL");
            tvDatosAlumno.setText("Estudiante: " + nombreAlumno + " (" + numeroControl + ")");
        }

        listaProductos = new ArrayList<>();

        // Configurar el RecyclerView para mostrar el menú con un adaptador y callback para recalcular totales
        rvProductos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductoAdapter(listaProductos, this::calcularTotal);
        rvProductos.setAdapter(adapter);

        // Cargar el menú disponible desde Firestore en tiempo real
        cargarMenuDesdeFirestore();

        // Verificar la ubicación del alumno (Geofencing contra el campus)
        verificarUbicacionCampus();

        // Configurar el botón para enviar el pedido a la base de datos
        btnEnviarPedido.setOnClickListener(v -> enviarPedidoAFirestore());
    }

    /**
     * Verifica si el radar GPS está activo en la configuración y valida que el alumno
     * se encuentre dentro del radio de 1 km del ITQ Plantel Centro.
     */
    private void verificarUbicacionCampus() {
        db.collection("config").document("sistema").get().addOnSuccessListener(doc -> {
            boolean radarActivo = false;
            if (doc.exists()) {
                Boolean activo = doc.getBoolean("radar_activo");
                if (activo != null) radarActivo = activo;
            }

            // Si la cafetería desactivó el radar, se permite hacer pedidos libremente sin validar ubicación
            if (!radarActivo) {
                btnEnviarPedido.setEnabled(true);
                btnEnviarPedido.setText("Enviar Pedido a la Cafetería");
                return;
            }

            // Si el radar está encendido, comprobar permisos de ubicación GPS
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                        LOCATION_PERMISSION_REQUEST_CODE);
                return;
            }

            // Obtener la última ubicación conocida del dispositivo
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    float[] results = new float[1];
                    Location.distanceBetween(location.getLatitude(), location.getLongitude(),
                            CAMPUS_LAT, CAMPUS_LNG, results);
                    float distanciaMeters = results[0];

                    // Si la distancia supera 1 km, bloquear el botón de envío
                    if (distanciaMeters > MAX_DISTANCE_METERS) {
                        btnEnviarPedido.setEnabled(false);
                        btnEnviarPedido.setText("Estás muy alejado de la ubicación");
                        Toast.makeText(this, "Estás muy alejado de la ubicación del ITQ (> 1 km)", Toast.LENGTH_LONG).show();
                    } else {
                        btnEnviarPedido.setEnabled(true);
                        btnEnviarPedido.setText("Enviar Pedido a la Cafetería");
                    }
                } else {
                    btnEnviarPedido.setEnabled(true);
                }
            });
        }).addOnFailureListener(e -> {
            btnEnviarPedido.setEnabled(true);
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                verificarUbicacionCampus();
            } else {
                Toast.makeText(this, "Se requiere permiso de ubicación para validar el campus", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Carga en tiempo real los platillos registrados en Firestore y filtra únicamente
     * aquellos que se encuentren marcados como disponibles por la cafetería.
     */
    private void cargarMenuDesdeFirestore() {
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
                            // Agregar al menú solo si está disponible
                            if (p.isDisponible()) {
                                listaProductos.add(p);
                            }
                        }
                        if (adapter != null) {
                            adapter.notifyDataSetChanged();
                        }
                    }
                });
    }

    /**
     * Calcula el monto total acumulado sumando el precio por la cantidad de cada producto seleccionado.
     */
    private void calcularTotal() {
        totalAcumulado = 0.0;
        for (Producto p : listaProductos) {
            totalAcumulado += (p.getPrecio() * p.getCantidad());
        }
        tvTotal.setText(String.format("Total: $%.2f", totalAcumulado));
    }

    /**
     * Filtra los productos con cantidad mayor a 0, construye el objeto Pedido
     * y lo almacena en Firestore, redirigiendo a la pantalla de seguimiento.
     */
    private void enviarPedidoAFirestore() {
        List<Producto> productosSeleccionados = new ArrayList<>();
        for (Producto p : listaProductos) {
            if (p.getCantidad() > 0) {
                productosSeleccionados.add(p);
            }
        }

        if (productosSeleccionados.isEmpty()) {
            Toast.makeText(this, "Selecciona al menos un producto presionando +", Toast.LENGTH_SHORT).show();
            return;
        }

        String notas = etNotas.getText().toString().trim();
        String idPedido = db.collection("pedidos").document().getId();

        // Crear el objeto Pedido con estatus inicial PENDIENTE y marca de tiempo actual
        Pedido pedido = new Pedido(
                idPedido,
                nombreAlumno,
                numeroControl,
                productosSeleccionados,
                totalAcumulado,
                notas,
                0, // tiempoEstimadoMinutos inicial asignado por la cafetería después
                "PENDIENTE",
                System.currentTimeMillis()
        );

        // Guardar el pedido en Firestore en la nube
        db.collection("pedidos").document(idPedido)
                .set(pedido)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(AlumnoActivity.this, "¡Pedido enviado a la cafetería con éxito!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(AlumnoActivity.this, SeguimientoActivity.class);
                    intent.putExtra("EXTRA_ID_PEDIDO", idPedido);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AlumnoActivity.this, "Error al enviar pedido: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
