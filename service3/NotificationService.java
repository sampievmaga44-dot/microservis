import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

public class NotificationService {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/notify", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes());
            String response = "{\"status\":\"sent\",\"message\":\"notification logged\"}";
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
            System.out.println("[NotificationService] notification: " + body);
        });
        server.start();
        System.out.println("[NotificationService] started on 8080");
    }
}
