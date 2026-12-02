package com.example.fasteat;

import android.app.AlertDialog;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

/**
 * Adaptador del menú de administración para la cafetería.
 * Permite alternar la disponibilidad (switch disponible/agotado) de cada platillo en tiempo real
 * y abrir un diálogo para editar su precio y descripción directamente en Firestore.
 */
public class AdminMenuAdapter extends RecyclerView.Adapter<AdminMenuAdapter.AdminViewHolder> {

    private List<Producto> listaProductos;
    private FirebaseFirestore db;

    public AdminMenuAdapter(List<Producto> listaProductos) {
        this.listaProductos = listaProductos;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_menu, parent, false);
        return new AdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);

        holder.tvNombre.setText(producto.getNombre());
        holder.tvDescripcion.setText(producto.getDescripcion());
        holder.tvPrecio.setText(String.format("$%.2f", producto.getPrecio()));
        holder.switchDisponible.setChecked(producto.isDisponible());

        // Actualizar la disponibilidad del platillo en Firestore al cambiar el estado del switch
        holder.switchDisponible.setOnCheckedChangeListener((buttonView, isChecked) -> {
            db.collection("menu_items").document(producto.getId())
                    .update("disponible", isChecked)
                    .addOnSuccessListener(aVoid -> Toast.makeText(buttonView.getContext(), producto.getNombre() + (isChecked ? " disponible" : " agotado"), Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(buttonView.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        // Botón para editar el precio y la descripción del platillo mediante un diálogo
        holder.btnEditar.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
            builder.setTitle("Editar: " + producto.getNombre());

            LinearLayout layout = new LinearLayout(v.getContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(50, 40, 50, 10);

            final EditText etPrecio = new EditText(v.getContext());
            etPrecio.setHint("Precio");
            etPrecio.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            etPrecio.setText(String.valueOf(producto.getPrecio()));
            layout.addView(etPrecio);

            final EditText etDesc = new EditText(v.getContext());
            etDesc.setHint("Descripción");
            etDesc.setText(producto.getDescripcion());
            layout.addView(etDesc);

            builder.setView(layout);

            builder.setPositiveButton("Guardar", (dialog, which) -> {
                try {
                    double nuevoPrecio = Double.parseDouble(etPrecio.getText().toString().trim());
                    String nuevaDesc = etDesc.getText().toString().trim();

                    // Actualizar precio y descripción en Firestore
                    db.collection("menu_items").document(producto.getId())
                            .update("precio", nuevoPrecio, "descripcion", nuevaDesc)
                            .addOnSuccessListener(aVoid -> Toast.makeText(v.getContext(), "Platillo actualizado", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                } catch (NumberFormatException ex) {
                    Toast.makeText(v.getContext(), "Precio no válido", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
            builder.show();
        });
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public static class AdminViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDescripcion, tvPrecio;
        Switch switchDisponible;
        Button btnEditar;

        public AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvAdminNombre);
            tvDescripcion = itemView.findViewById(R.id.tvAdminDescripcion);
            tvPrecio = itemView.findViewById(R.id.tvAdminPrecio);
            switchDisponible = itemView.findViewById(R.id.switchDisponible);
            btnEditar = itemView.findViewById(R.id.btnEditarPlatillo);
        }
    }
}
