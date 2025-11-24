package RegresionCocinaTest;

import controlador.CocinaObserver;
import modelo.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import servicio.Cocina;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class QA008_CocinaRegressionTest {

    static class DummyCocinaObserver implements CocinaObserver {
        int nuevos = 0;
        int completados = 0;
        String ultimaAlerta;
        Pedido ultimoPedidoNuevo;
        String ultimoIdCompletado;

        @Override
        public void mostrarNuevoPedido(Pedido pedido) {
            nuevos++;
            ultimoPedidoNuevo = pedido;
        }

        @Override
        public void mostrarAlerta(String mensaje) {
            ultimaAlerta = mensaje;
        }

        @Override
        public void pedidoCompletado(String idPedido) {
            completados++;
            ultimoIdCompletado = idPedido;
        }
    }

    @Test
    @DisplayName("QA-008 - Al recibir un pedido queda PENDIENTE y se notifica al observer")
    void QA008_recibirPedido_pendienteYNotificacion() {
        Cocina cocina = new Cocina();
        DummyCocinaObserver obs = new DummyCocinaObserver();
        cocina.agregarObservador(obs);

        Pedido pedido = new Pedido("PED-TEST");

        cocina.recibirPedido(pedido);

        List<Pedido> pendientes = cocina.mostrarPedidosPendientes();
        assertEquals(1, pendientes.size(), "Debe haber 1 pedido pendiente");
        assertEquals("PED-TEST", pendientes.get(0).getId());
        assertEquals("PENDIENTE", pedido.getEstado());

        assertEquals(1, obs.nuevos, "Debe haberse notificado 1 nuevo pedido");
        assertSame(pedido, obs.ultimoPedidoNuevo);
        assertNotNull(obs.ultimaAlerta);
        assertTrue(obs.ultimaAlerta.startsWith("¡Nuevo pedido recibido!"));
    }

    @Test
    @DisplayName("QA-008 - Al marcar pedido como listo pasa a LISTO y se notifica al observer")
    void QA008_marcarPedidoListo_estadoListoYNotificacion() {
        Cocina cocina = new Cocina();
        DummyCocinaObserver obs = new DummyCocinaObserver();
        cocina.agregarObservador(obs);

        Pedido pedido = new Pedido("PED-123");
        cocina.recibirPedido(pedido); // primero lo dejamos pendiente

        cocina.marcarPedidoListo("PED-123");

        assertTrue(cocina.mostrarPedidosPendientes().isEmpty(),
                "La lista de pendientes debe quedar vacía");

        assertEquals("LISTO", pedido.getEstado());

        assertEquals(1, obs.completados, "Debe haberse notificado 1 pedido completado");
        assertEquals("PED-123", obs.ultimoIdCompletado);
        assertNotNull(obs.ultimaAlerta);
        assertTrue(obs.ultimaAlerta.startsWith("¡Pedido listo!"));
    }
}
