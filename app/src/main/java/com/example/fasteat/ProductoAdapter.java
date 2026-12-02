package com.example.fasteat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * Adaptador para mostrar la lista de productos del menú en la pantalla del alumno.
 * Gestiona los botones de incremento (+) y decremento (-) de cantidad por cada platillo
 * y notifica los cambios para recalcular el total en tiempo real.
 */
public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    /**
     * Interfaz para notificar cuando la cantidad de algún producto cambia.
     */
    public interface OnCantidadChangeListener {
        void onCantidadChanged();
    }

    private List<Producto> listaProductos;
    private OnCantidadChangeListener listener;

    public ProductoAdapter(List<Producto> listaProductos, OnCantidadChangeListener listener) {
        this.listaProductos = listaProductos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);

        holder.tvNombre.setText(producto.getNombre());
        holder.tvDescripcion.setText(producto.getDescripcion());
        holder.tvPrecio.setText(String.format("$%.2f", producto.getPrecio()));
        holder.tvCantidad.setText(String.valueOf(producto.getCantidad()));

        // Botón para aumentar la cantidad del producto
        holder.btnMas.setOnClickListener(v -> {
            producto.setCantidad(producto.getCantidad() + 1);
            holder.tvCantidad.setText(String.valueOf(producto.getCantidad()));
            if (listener != null) listener.onCantidadChanged();
        });

        // Botón para disminuir la cantidad del producto (mínimo 0)
        holder.btnMenos.setOnClickListener(v -> {
            if (producto.getCantidad() > 0) {
                producto.setCantidad(producto.getCantidad() - 1);
                holder.tvCantidad.setText(String.valueOf(producto.getCantidad()));
                if (listener != null) listener.onCantidadChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDescripcion, tvPrecio, tvCantidad;
        Button btnMas, btnMenos;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreProducto);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnMas = itemView.findViewById(R.id.btnMas);
            btnMenos = itemView.findViewById(R.id.btnMenos);
        }
    }
}
