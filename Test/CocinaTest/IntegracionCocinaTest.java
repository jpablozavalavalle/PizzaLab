package CocinaTest;

import controlador.CocinaObserver;
import modelo.Pedido;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import repositorio.PedidoRepositoryMemoria;

import java.util.Collections;

import static org.mockito.Mockito.*;
import servicio.PedidoFacade;

class IntegracionCocinaTest {

    @Test
    void pruebaIntegracionNotificacionACocinaObserver() {

        PedidoRepositoryMemoria repo = new PedidoRepositoryMemoria();

        PedidoFacade facade = new PedidoFacade(repo);

        CocinaObserver obsMock = mock(CocinaObserver.class);

        facade.agregarObserver(obsMock);

        Pedido pedido = new Pedido(
                "TEST-001",
                "Comer aquí",
                "Billetera digital",
                "Margarita",
                "Grande",
                "Clásica",
                Collections.emptyList(),
                1,
                "Boleta",
                "12345678"
        );

        facade.guardarPedido(pedido);


        verify(obsMock, times(1)).mostrarNuevoPedido(pedido);

        verify(obsMock, times(1)).mostrarAlerta(contains("TEST-001"));
    }
}
