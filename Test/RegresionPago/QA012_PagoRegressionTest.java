package RegresionPago;

import modelo.Americana;
import modelo.Comprobante;
import modelo.PagoBilleteraDigitalStrategy;
import modelo.PagoTarjetaStrategy;
import modelo.Pedido;
import modelo.Pizza;
import repositorio.PedidoRepository;
import repositorio.PedidoRepositoryMemoria;
import servicio.MetodoPagoStrategy;
import servicio.PedidoFacade;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class QA012_PagoRegressionTest {

    @Test
    @DisplayName("QA-012 - Pago con tarjeta genera comprobante correcto")
    void QA012_pagoTarjeta_generarComprobanteCorrecto() {
        Pedido pedido = new Pedido("PED-TARJETA");
        Pizza pizza = new Americana("GRANDE", "CLASICA");
        pedido.agregarProducto(pizza);

        MetodoPagoStrategy strategy = new PagoTarjetaStrategy();

        Comprobante comprobante = strategy.pagar(pedido);

        assertNotNull(comprobante, "El comprobante no debe ser null");
        assertNotNull(comprobante.getId(), "El id del comprobante no debe ser null");
        assertTrue(comprobante.getId().startsWith("INV-"),
                "El id de comprobante de tarjeta debe empezar con 'INV-'");

        assertSame(pedido, comprobante.getPedido(),
                "El comprobante debe estar asociado al mismo pedido");
        assertEquals(pedido.calcularTotal(), comprobante.getMontoTotal(), 0.0001,
                "El monto total debe coincidir con el total del pedido");

        String texto = comprobante.generarTexto();
        assertTrue(texto.contains("Pago con POS exitoso"),
                "El texto debe indicar pago con POS exitoso");
    }

    @Test
    @DisplayName("QA-012 - Pago con billetera genera comprobante correcto")
    void QA012_pagoBilletera_generarComprobanteCorrecto() {
        Pedido pedido = new Pedido("PED-BILLETERA");
        Pizza pizza = new Americana("MEDIANA", "CLASICA");
        pedido.agregarProducto(pizza);

        MetodoPagoStrategy strategy = new PagoBilleteraDigitalStrategy();

        Comprobante comprobante = strategy.pagar(pedido);

        assertNotNull(comprobante);
        assertNotNull(comprobante.getId());
        assertTrue(comprobante.getId().startsWith("BIL-"),
                "El id de comprobante de billetera debe empezar con 'BIL-'");

        assertSame(pedido, comprobante.getPedido());
        assertEquals(pedido.calcularTotal(), comprobante.getMontoTotal(), 0.0001);

        String texto = comprobante.generarTexto();
        assertTrue(texto.contains("Pago con QR exitoso"),
                "El texto debe indicar pago con QR exitoso");
    }

    @Test
    @DisplayName("QA-012 - PedidoFacade orquesta pago y guarda pedido en repositorio")
    void QA012_pedidoFacade_realizarPedido_guardaYPagaCorrectamente() {
        PedidoRepository repoMemoria = new PedidoRepositoryMemoria();
        PedidoFacade facade = new PedidoFacade(repoMemoria);

        List<Pizza> productos = new ArrayList<>();
        productos.add(new Americana("GRANDE", "CLASICA"));

        MetodoPagoStrategy strategy = new PagoTarjetaStrategy();

        Comprobante comprobante = facade.realizarPedido(productos, strategy);

        assertNotNull(comprobante, "El comprobante no debe ser null");
        assertNotNull(comprobante.getPedido(), "El pedido dentro del comprobante no debe ser null");

        Pedido pedidoGenerado = comprobante.getPedido();

        List<Pedido> pedidosGuardados = repoMemoria.obtenerTodos();
        assertEquals(1, pedidosGuardados.size(),
                "Debe haberse guardado exactamente un pedido en el repositorio");
        Pedido pedidoGuardado = pedidosGuardados.get(0);

        assertSame(pedidoGenerado, pedidoGuardado,
                "El pedido guardado debe ser el mismo que el del comprobante");

        assertNotNull(pedidoGuardado.getId());
        assertTrue(pedidoGuardado.getId().startsWith("PED-"),
                "El ID del pedido debe empezar con 'PED-'");

        double total = pedidoGuardado.calcularTotal();
        assertTrue(total > 0, "El total del pedido debe ser mayor que 0");
        assertEquals(total, comprobante.getMontoTotal(), 0.0001,
                "El monto del comprobante debe coincidir con el total del pedido");
    }
}
