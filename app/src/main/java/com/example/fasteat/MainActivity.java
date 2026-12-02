package com.example.fasteat;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Actividad principal de bienvenida e inicio de sesión.
 * Permite elegir entre ingresar como Alumno (capturando nombre y número de control)
 * o como personal de Cafetería mediante un diálogo con contraseña de acceso.
 */
public class MainActivity extends AppCompatActivity {

    private EditText etNombreAlumno, etCorreoAlumno;
    private Button btnEntrarAlumno, btnEntrarCafeteria;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Vincular vistas de la interfaz XML con las variables Java
        etNombreAlumno = findViewById(R.id.etNombreAlumno);
        etCorreoAlumno = findViewById(R.id.etCorreoAlumno);
        btnEntrarAlumno = findViewById(R.id.btnEntrarAlumno);
        btnEntrarCafeteria = findViewById(R.id.btnEntrarCafeteria);

        // Configurar acción del botón "Ingresar como Alumno"
        btnEntrarAlumno.setOnClickListener(v -> {
            String nombre = etNombreAlumno.getText().toString().trim();
            String correo = etCorreoAlumno.getText().toString().trim().toLowerCase();

            // Validar que los campos no estén vacíos antes de continuar
            if (nombre.isEmpty() || correo.isEmpty()) {
                Toast.makeText(MainActivity.this, "Por favor ingresa tu nombre y correo institucional", Toast.LENGTH_SHORT).show();
            } else if (!correo.endsWith("@queretaro.tecnm.mx")) {
                // Si el dominio no es @queretaro.tecnm.mx
                Toast.makeText(MainActivity.this, "Correo inválido", Toast.LENGTH_SHORT).show();
            } else {
                // Validar que el usuario antes del @ tenga entre 6 y 10 caracteres
                String usuario = correo.substring(0, correo.indexOf("@"));
                if (usuario.length() < 6 || usuario.length() > 10) {
                    Toast.makeText(MainActivity.this, "Correo inválido", Toast.LENGTH_SHORT).show();
                } else {
                    // Pasar a la pantalla del alumno enviando sus datos por Intent
                    Intent intent = new Intent(MainActivity.this, AlumnoActivity.class);
                    intent.putExtra("EXTRA_NOMBRE", nombre);
                    intent.putExtra("EXTRA_CORREO", correo);
                    intent.putExtra("EXTRA_NCONTROL", correo);
                    startActivity(intent);
                }
            }
        });

        // Configurar acción del botón "Ingresar como Cafetería" (Abre un diálogo de acceso seguro)
        btnEntrarCafeteria.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Acceso Cafetería");

            // Crear un diseño dinámico para el diálogo con campos de usuario y contraseña
            LinearLayout layout = new LinearLayout(MainActivity.this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(50, 40, 50, 10);

            final EditText etUser = new EditText(MainActivity.this);
            etUser.setHint("Usuario");
            layout.addView(etUser);

            final EditText etPass = new EditText(MainActivity.this);
            etPass.setHint("Contraseña");
            etPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            layout.addView(etPass);

            builder.setView(layout);

            // Validar credenciales fijas de la cafetería al hacer clic en Ingresar
            builder.setPositiveButton("Ingresar", (dialog, which) -> {
                String usuario = etUser.getText().toString().trim();
                String password = etPass.getText().toString().trim();

                if (usuario.equals("cafeteria") && password.equals("123456")) {
                    // Acceso correcto al panel principal de la cafetería
                    Intent intent = new Intent(MainActivity.this, CafeteriaHubActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

            builder.show();
        });
    }
}
