import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;

public class TinyServer {
    static final String BASE = "c:\\Users\\k\\Documents\\app_h\\";

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 9090), 0);

        // Generic handler: serves any file from BASE directory
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            String filePath = BASE + path.substring(1).replace("/", File.separator);
            File f = new File(filePath);

            // Add CORS and PWA-friendly headers
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Service-Worker-Allowed", "/");

            if (!f.exists() || f.isDirectory()) {
                byte[] msg = "404 Not Found".getBytes();
                exchange.getResponseHeaders().set("Content-Type", "text/plain");
                exchange.sendResponseHeaders(404, msg.length);
                exchange.getResponseBody().write(msg);
                exchange.getResponseBody().close();
                return;
            }

            byte[] bytes = Files.readAllBytes(f.toPath());
            String ct = getContentType(f.getName());
            exchange.getResponseHeaders().set("Content-Type", ct);

            // No-cache for SW & manifest to allow updates
            if (f.getName().equals("sw.js") || f.getName().equals("manifest.json")) {
                exchange.getResponseHeaders().set("Cache-Control", "no-cache");
            }

            String method = exchange.getRequestMethod();
            if (method.equalsIgnoreCase("HEAD")) {
                exchange.sendResponseHeaders(200, -1);
            } else {
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
            exchange.getResponseBody().close();
        });

        server.setExecutor(null);
        server.start();
        System.out.println("TINY_SERVER_OK_9090");
    }

    static String getContentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=UTF-8";
        if (name.endsWith(".css"))  return "text/css; charset=UTF-8";
        if (name.endsWith(".js"))   return "application/javascript; charset=UTF-8";
        if (name.endsWith(".json")) return "application/manifest+json; charset=UTF-8";
        if (name.endsWith(".png"))  return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".svg"))  return "image/svg+xml";
        if (name.endsWith(".ico"))  return "image/x-icon";
        return "application/octet-stream";
    }
}
