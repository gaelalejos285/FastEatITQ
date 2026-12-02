package com.example.fasteat;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Pruebas unitarias locales para la lógica de negocio de FastEatITQ.
 * Se ejecutan en la máquina de desarrollo (host) con JUnit 4.
 */
public class ExampleUnitTest {

    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void testProductoCalculations() {
        // Verificar que el modelo Producto almacene correctamente precio y cantidad
        Producto producto = new Producto("1", "Torta de Jamón", "Pan con jamón", 35.0, 2, true);
        
        assertEquals("1", producto.getId());
        assertEquals("Torta de Jamón", producto.getNombre());
        assertEquals(35.0, producto.getPrecio(), 0.001);
        assertEquals(2, producto.getCantidad());
        assertTrue(producto.isDisponible());

        // Comprobar cálculo parcial del producto (precio * cantidad)
        double subtotal = producto.getPrecio() * producto.getCantidad();
        assertEquals(70.0, subtotal, 0.001);
    }

    @Test
    public void testPedidoModel() {
        // Verificar que el modelo Pedido almacene adecuadamente los datos de la orden
        Pedido pedido = new Pedido("p1", "Juan Pérez", "19130000", null, 70.0, "Sin cebolla", 15, "PENDIENTE", System.currentTimeMillis());

        assertEquals("p1", pedido.getIdPedido());
        assertEquals("Juan Pérez", pedido.getNombreAlumno());
        assertEquals("19130000", pedido.getNumeroControl());
        assertEquals(70.0, pedido.getTotal(), 0.001);
        assertEquals("Sin cebolla", pedido.getNotas());
        assertEquals(15, pedido.getTiempoEstimadoMinutos());
        assertEquals("PENDIENTE", pedido.getEstado());
    }
}
