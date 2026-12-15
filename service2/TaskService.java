import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.*;
import java.sql.*;

public class TaskService {
    static final String DB_URL = System.getenv("DB_URL");
    static final String DB_USER = System.getenv("DB_USER");
    static final String DB_PASS = System.getenv("DB_PASS");
    static final String USER_SVC = System.getenv("USER_SERVICE_URL");

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/tasks", exchange -> {
            String method = exchange.getRequestMethod();
            String response = "";
            int status = 200;
            try {
                Class.forName("org.postgresql.Driver");
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                    if ("POST".equals(method)) {
                        String body = new String(exchange.getRequestBody().readAllBytes());
                        int userId = Integer.parseInt(body.replaceAll(".*\"userId\"\\s*:\\s*(\\d+).*", "$1"));
                        String title = body.replaceAll(".*\"title\"\\s*:\\s*\"([^\"]+)\".*", "$1");
                        HttpClient client = HttpClient.newHttpClient();
                        HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create(USER_SVC + "/users")).GET().build();
                        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                        if (resp.statusCode() != 200) throw new RuntimeException("User service unavailable");
                        PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO tasks(user_id, title) VALUES(?,?) RETURNING id");
                        ps.setInt(1, userId);
                        ps.setString(2, title);
                        ResultSet rs = ps.executeQuery();
                        rs.next();
                        response = "{\"id\":" + rs.getInt(1) + ",\"userId\":" + userId + ",\"title\":\"" + title + "\"}";
                    } else {
                        ResultSet rs = conn.createStatement().executeQuery("SELECT id, user_id, title FROM tasks ORDER BY id");
                        StringBuilder sb = new StringBuilder("[");
                        while (rs.next()) {
                            if (sb.length() > 1) sb.append(",");
                            sb.append("{\"id\":").append(rs.getInt(1))
                              .append(",\"userId\":").append(rs.getInt(2))
                              .append(",\"title\":\"").append(rs.getString(3)).append("\"}");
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
            System.out.println("[TaskService] " + method + " /tasks -> " + status);
        });
        server.start();
        System.out.println("[TaskService] started on 8080");
    }
}
