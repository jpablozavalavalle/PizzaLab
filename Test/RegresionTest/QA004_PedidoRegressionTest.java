package RegresionTest;

import controlador.PedidoControlador;
import modelo.Ingrediente;
import modelo.Pedido;
import repositorio.PedidoRepository;
import repositorio.PedidoRepositoryMemoria;
import servicio.PedidoFacade;
import servicio.PizzaBuilder;
import servicio.PizzaFactory;
import vista.BienvenidaVista;
import vista.CocinaVista;
import vista.InicioVista;
import vista.ProcesoPagoVista;
import vista.TipoConsumoPagoVista;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class QA004_PedidoRegressionTest {

    @Test
    @DisplayName("QA-004 - Flujo completo de pedido no se rompe tras cambios")
    void QA004_confirmarPedido_creaYGuardaPedidoCorrectamente() {

        BienvenidaVista bienvenidaVista = new BienvenidaVista();
        TipoConsumoPagoVista consumoVista = new TipoConsumoPagoVista();
        InicioVista inicioVista = new InicioVista();
        ProcesoPagoVista pagoVista = new ProcesoPagoVista();
        CocinaVista cocinaVista = new CocinaVista();

        bienvenidaVista.setVisible(false);
        consumoVista.setVisible(false);
        inicioVista.setVisible(false);
        pagoVista.setVisible(false);
        cocinaVista.setVisible(false);

        PedidoRepository repoMemoria = new PedidoRepositoryMemoria();
        PedidoFacade pedidoFacade = new PedidoFacade(repoMemoria);

        PizzaFactory pizzaFactory = new PizzaFactory();
        PizzaBuilder pizzaBuilder = new PizzaBuilder();

        PedidoControlador controlador = new PedidoControlador(
                bienvenidaVista,
                consumoVista,
                inicioVista,
                pagoVista,
                cocinaVista,
                pizzaFactory,
                pizzaBuilder,
                pedidoFacade
        );

        controlador.seleccionarTipoConsumo("LOCAL");
        controlador.seleccionarMetodoPago("TARJETA");
        controlador.agregarPizzaPredisenada("Americana", "GRANDE", "CLASICA");

        List<Ingrediente> extras = new ArrayList<>();
        extras.add(new Ingrediente("Champiñones", 2.0));
        extras.add(new Ingrediente("Queso extra", 1.5));
        controlador.seleccionarIngredientes(extras);
        controlador.seleccionarCantidad(2);

        controlador.seleccionarTipoComprobante("BOLETA");
        controlador.ingresarDocumento("12345678");

        controlador.confirmarPedido();


        List<Pedido> pedidosGuardados = repoMemoria.obtenerTodos();
        assertEquals(1, pedidosGuardados.size(),
                "Debe haberse guardado exactamente un pedido en el repositorio en memoria");

        Pedido pedidoGuardado = pedidosGuardados.get(0);

        assertNotNull(pedidoGuardado.getId(), "El ID del pedido no debe ser null");
        assertTrue(pedidoGuardado.getId().startsWith("PED"),
                "El ID del pedido debe iniciar con 'PED'");

        assertEquals("LOCAL", pedidoGuardado.getTipoConsumo());
        assertEquals("TARJETA", pedidoGuardado.getMetodoPago());
        assertEquals("Americana", pedidoGuardado.getNombrePizza());
        assertEquals("GRANDE", pedidoGuardado.getTamanio());
        assertEquals("CLASICA", pedidoGuardado.getMasa());
        assertEquals(2, pedidoGuardado.getCantidad());
        assertEquals("BOLETA", pedidoGuardado.getTipoComprobante());
        assertEquals("12345678", pedidoGuardado.getDocumento());

        double total = pedidoGuardado.getTotal();
        assertTrue(total > 0, "El total del pedido debe ser mayor que 0");

    }
}
