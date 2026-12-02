package com.example.fasteat;

/**
 * Modelo de datos (POJO) que representa un Producto o platillo del menú de la cafetería.
 * Incluye propiedades como ID, nombre, descripción, precio, cantidad seleccionada y disponibilidad.
 */
public class Producto {
    private String id;
    private String nombre;
    private String descripcion;
    private double precio;
    private int cantidad;
    private boolean disponible;

    // Constructor vacío requerido por Firebase Firestore para la deserialización de objetos
    public Producto() {}

    public Producto(String id, String nombre, String descripcion, double precio, int cantidad, boolean disponible) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.cantidad = cantidad;
        this.disponible = disponible;
    }

    // Getters y Setters para acceder y modificar las propiedades del producto
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
