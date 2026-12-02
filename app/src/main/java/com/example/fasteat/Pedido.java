package com.example.fasteat;

import java.util.List;

/**
 * Modelo de datos (POJO) que representa una orden o pedido realizado por un alumno.
 * Contiene información del estudiante, lista de productos solicitados, costo total, notas,
 * tiempo estimado de entrega, estado actual y marca de tiempo (timestamp).
 */
public class Pedido {
    private String idPedido;
    private String nombreAlumno;
    private String numeroControl;
    private List<Producto> productos;
    private double total;
    private String notas;
    private int tiempoEstimadoMinutos;
    private String estado;
    private long timestamp;

    // Constructor vacío requerido por Firebase Firestore para deserializar documentos
    public Pedido() {}

    public Pedido(String idPedido, String nombreAlumno, String numeroControl, List<Producto> productos, double total, String notas, int tiempoEstimadoMinutos, String estado, long timestamp) {
        this.idPedido = idPedido;
        this.nombreAlumno = nombreAlumno;
        this.numeroControl = numeroControl;
        this.productos = productos;
        this.total = total;
        this.notas = notas;
        this.tiempoEstimadoMinutos = tiempoEstimadoMinutos;
        this.estado = estado;
        this.timestamp = timestamp;
    }

    // Getters y Setters para las propiedades del pedido
    public String getIdPedido() { return idPedido; }
    public void setIdPedido(String idPedido) { this.idPedido = idPedido; }

    public String getNombreAlumno() { return nombreAlumno; }
    public void setNombreAlumno(String nombreAlumno) { this.nombreAlumno = nombreAlumno; }

    public String getNumeroControl() { return numeroControl; }
    public void setNumeroControl(String numeroControl) { this.numeroControl = numeroControl; }

    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public int getTiempoEstimadoMinutos() { return tiempoEstimadoMinutos; }
    public void setTiempoEstimadoMinutos(int tiempoEstimadoMinutos) { this.tiempoEstimadoMinutos = tiempoEstimadoMinutos; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
