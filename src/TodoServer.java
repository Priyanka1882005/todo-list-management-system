import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TodoServer {

    static List<String> tasks = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/", TodoServer::handleHome);
        server.createContext("/style.css", TodoServer::handleCSS);
        server.createContext("/script.js", TodoServer::handleJS);
        server.createContext("/add", TodoServer::handleAdd);
        server.createContext("/tasks", TodoServer::handleTasks);
        server.createContext("/delete", TodoServer::handleDelete);

        System.out.println("Server started...");
        System.out.println("Open http://localhost:8080");

        server.start();
    }

    // Send HTML
    static void handleHome(HttpExchange exchange) throws IOException {

        Path path = Path.of("web/index.html");

        byte[] response = Files.readAllBytes(path);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/html"
        );

        exchange.sendResponseHeaders(200, response.length);

        OutputStream output = exchange.getResponseBody();
        output.write(response);
        output.close();
    }

    // Send CSS
    static void handleCSS(HttpExchange exchange) throws IOException {

        Path path = Path.of("web/style.css");

        byte[] response = Files.readAllBytes(path);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/css"
        );

        exchange.sendResponseHeaders(200, response.length);

        OutputStream output = exchange.getResponseBody();
        output.write(response);
        output.close();
    }

    // Send JavaScript
    static void handleJS(HttpExchange exchange) throws IOException {

        Path path = Path.of("web/script.js");

        byte[] response = Files.readAllBytes(path);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/javascript"
        );

        exchange.sendResponseHeaders(200, response.length);

        OutputStream output = exchange.getResponseBody();
        output.write(response);
        output.close();
    }

    // Add task
    static void handleAdd(HttpExchange exchange) throws IOException {

        String query = exchange.getRequestURI().getQuery();

        String task = query.substring(
                query.indexOf("=") + 1
        );

        task = URLDecoder.decode(
                task,
                StandardCharsets.UTF_8
        );

        tasks.add(task);

        sendResponse(
                exchange,
                "Task added successfully"
        );
    }

    // Get all tasks
    static void handleTasks(HttpExchange exchange) throws IOException {

        StringBuilder json = new StringBuilder();

        json.append("[");

        for (int i = 0; i < tasks.size(); i++) {

            json.append("\"")
                    .append(
                            tasks.get(i)
                                    .replace("\\", "\\\\")
                                    .replace("\"", "\\\"")
                    )
                    .append("\"");

            if (i < tasks.size() - 1) {
                json.append(",");
            }
        }

        json.append("]");

        byte[] response =
                json.toString()
                        .getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json"
        );

        exchange.sendResponseHeaders(
                200,
                response.length
        );

        OutputStream output = exchange.getResponseBody();

        output.write(response);
        output.close();
    }

    // Delete task
    static void handleDelete(HttpExchange exchange) throws IOException {

        String query = exchange.getRequestURI().getQuery();

        String task = query.substring(
                query.indexOf("=") + 1
        );

        task = URLDecoder.decode(
                task,
                StandardCharsets.UTF_8
        );

        tasks.remove(task);

        sendResponse(
                exchange,
                "Task deleted successfully"
        );
    }

    // Send text response
    static void sendResponse(
            HttpExchange exchange,
            String message
    ) throws IOException {

        byte[] response =
                message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain"
        );

        exchange.sendResponseHeaders(
                200,
                response.length
        );

        OutputStream output =
                exchange.getResponseBody();

        output.write(response);
        output.close();
    }
}