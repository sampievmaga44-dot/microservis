import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.sql.*;

public class UserService {
    static final String DB_URL = System.getenv("DB_URL");
    static final String DB_USER = System.getenv("DB_USER");
    static final String DB_PASS = System.getenv("DB_PASS");

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/users", exchange -> {
            String method = exchange.getRequestMethod();
            String response = "";
            int status = 200;
            try {
                Class.forName("org.postgresql.Driver");
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                    if ("POST".equals(method)) {
                        String body = new String(exchange.getRequestBody().readAllBytes());
                        String name = body.replaceAll(".*\"name\"\\s*:\\s*\"([^\"]+)\".*", "$1");
                        PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO users(name) VALUES(?) RETURNING id");
                        ps.setString(1, name);
                        ResultSet rs = ps.executeQuery();
                        rs.next();
                        response = "{\"id\":" + rs.getInt(1) + ",\"name\":\"" + name + "\"}";
                    } else {
                        ResultSet rs = conn.createStatement().executeQuery("SELECT id, name FROM users ORDER BY id");
                        StringBuilder sb = new StringBuilder("[");
                        while (rs.next()) {
                            if (sb.length() > 1) sb.append(",");
                            sb.append("{\"id\":").append(rs.getInt(1))
                              .append(",\"name\":\"").append(rs.getString(2)).append("\"}");
                        }
                        sb.append("]");
                        response = sb.toString();
                    }
                }
            } catch (Exception e) {
                status = 500;
                response = "{\"error\":\"" + e.getMessage() + "\"}";
            }
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, response.getBytes().length);
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
            System.out.println("[UserService] " + method + " /users -> " + status);
        });
        server.start();
        System.out.println("[UserService] started on 8080");
    }
}
