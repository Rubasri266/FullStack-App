import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;

public class App {
    static Map<Integer, String> tasks = new LinkedHashMap<>();
    static int nextId = 1;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8080), 0);
        server.createContext("/", ex -> {
            byte[] out;
            String type = "text/html";
            if (ex.getRequestURI().getPath().equals("/api/tasks")) {
                if (ex.getRequestMethod().equals("POST")) {
                    String text = new String(ex.getRequestBody().readAllBytes(), "UTF-8").trim();
                    if (!text.isEmpty()) tasks.put(nextId++, text);
                } else if (ex.getRequestMethod().equals("DELETE")) {
                    tasks.remove(Integer.parseInt(ex.getRequestURI().getQuery().substring(3)));
                }
                List<String> list = new ArrayList<>();
                tasks.forEach((id, text) -> list.add("{\"id\":" + id + ",\"text\":\""
                        + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"}"));
                out = ("[" + String.join(",", list) + "]").getBytes("UTF-8");
                type = "application/json";
            } else {
                out = Files.readAllBytes(Path.of("index.html"));
            }
            ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        System.out.println("Open http://localhost:8080");
    }
}