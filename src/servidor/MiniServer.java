package servidor;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import controlador.PedidoControlador;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class MiniServer {

    private static PedidoControlador controlador;

    public static void iniciarServidor(PedidoControlador ctrl) throws IOException {
        controlador = ctrl;

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/procesarPedido", new ProcesarPedidoHandler());

        System.out.println("Servidor HTTP iniciado en http://localhost:8080");
        server.start();
    }

    static class ProcesarPedidoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {

            long inicio = System.currentTimeMillis();

            controlador.confirmarPedido();

            long fin = System.currentTimeMillis();

            String respuesta = "{\"status\":\"OK\", \"tiempo\":" + (fin - inicio) + "}";

            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, respuesta.length());

            OutputStream os = exchange.getResponseBody();
            os.write(respuesta.getBytes());
            os.close();
        }
    }
}
