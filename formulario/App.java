import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class App {
    static final String[] CAMPOS = {"nombres", "apellidos", "documento", "correo", "telefono", "ficha"};
    static final int[] MAX = {80, 80, 15, 100, 15, 10};
    static Path archivo = Path.of(System.getenv().getOrDefault("DATOS", "aprendices.tsv"));

    public static void main(String[] args) throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress("localhost", 8080), 0);
        s.createContext("/", App::atender);
        s.start();
        System.out.println("Abre http://localhost:8080  (Ctrl+C para detener)");
    }

    static void atender(HttpExchange e) throws IOException {
        int codigo = 200;
        String html;
        try {
            String ruta = e.getRequestURI().getPath();
            Map<String, String> datos = new HashMap<>();
            String mensaje = "";
            if (e.getRequestMethod().equals("POST")) {
                datos = leer(new String(e.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                List<String[]> lista = cargar();
                String original = datos.getOrDefault("original", "");
                if (ruta.equals("/eliminar")) {
                    lista.removeIf(a -> a[2].equals(original));
                    guardar(lista);
                    mensaje = "Aprendiz eliminado.";
                    datos.clear();
                } else {
                    mensaje = validar(datos, lista, original);
                    if (mensaje.isEmpty()) {
                        String[] nuevo = new String[CAMPOS.length];
                        for (int i = 0; i < CAMPOS.length; i++) nuevo[i] = datos.getOrDefault(CAMPOS[i], "");
                        lista.removeIf(a -> a[2].equals(original));
                        lista.add(nuevo);
                        guardar(lista);
                        mensaje = "Registro guardado.";
                        datos.clear();
                    } else codigo = 400;
                }
            } else if (ruta.equals("/editar")) {
                String doc = leer(Objects.toString(e.getRequestURI().getRawQuery(), "")).getOrDefault("documento", "");
                for (String[] a : cargar())
                    if (a[2].equals(doc)) {
                        for (int i = 0; i < CAMPOS.length; i++) datos.put(CAMPOS[i], a[i]);
                        datos.put("original", doc);
                    }
            }
            html = pagina(datos, mensaje, cargar());
        } catch (Exception ex) {
            ex.printStackTrace();
            codigo = 500;
            html = "Ocurrió un error. Intenta de nuevo.";
        }
        byte[] b = html.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        e.sendResponseHeaders(codigo, b.length);
        e.getResponseBody().write(b);
        e.close();
    }

    static Map<String, String> leer(String cuerpo) {
        Map<String, String> m = new HashMap<>();
        for (String par : cuerpo.split("&")) {
            String[] kv = par.split("=", 2);
            if (kv.length == 2)
                m.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8).replaceAll("[\\t\\r\\n]", " ").trim());
        }
        return m;
    }

    static String validar(Map<String, String> d, List<String[]> lista, String original) {
        for (int i = 0; i < CAMPOS.length; i++) {
            String v = d.getOrDefault(CAMPOS[i], "");
            if (v.isEmpty() && !CAMPOS[i].equals("telefono")) return "El campo " + CAMPOS[i] + " es obligatorio.";
            if (v.length() > MAX[i]) return "El campo " + CAMPOS[i] + " admite máximo " + MAX[i] + " caracteres.";
        }
        if (!d.get("documento").matches("[A-Za-z0-9]+")) return "El documento solo admite letras y números.";
        if (!d.get("correo").matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) return "El correo no tiene un formato válido.";
        for (String[] a : lista)
            if (a[2].equals(d.get("documento")) && !a[2].equals(original)) return "Ese documento ya está registrado.";
        return "";
    }

    static List<String[]> cargar() throws IOException {
        List<String[]> lista = new ArrayList<>();
        if (Files.exists(archivo))
            for (String linea : Files.readAllLines(archivo)) lista.add(linea.split("\t", -1));
        return lista;
    }

    static void guardar(List<String[]> lista) throws IOException {
        List<String> lineas = new ArrayList<>();
        for (String[] a : lista) lineas.add(String.join("\t", a));
        Files.write(archivo, lineas);
    }

    static String esc(String t) {
        return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    static String pagina(Map<String, String> d, String mensaje, List<String[]> lista) {
        StringBuilder h = new StringBuilder("<!DOCTYPE html><html lang='es'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width, initial-scale=1'><title>Registro de aprendices</title>"
            + "<style>body{font-family:sans-serif;max-width:600px;margin:auto;padding:16px}"
            + "input{display:block;width:100%;box-sizing:border-box;padding:8px;margin-bottom:8px}"
            + "button{padding:8px 16px}li{margin:8px 0;overflow-wrap:anywhere}li form{display:inline}</style></head><body><main>"
            + "<h1>Registro de aprendices</h1>");
        h.append("<p role='status'><strong>").append(esc(mensaje)).append("</strong></p><form method='post' action='/'>");
        h.append("<input type='hidden' name='original' value=\"").append(esc(d.getOrDefault("original", ""))).append("\">");
        for (String c : CAMPOS)
            h.append("<label for='").append(c).append("'>").append(Character.toUpperCase(c.charAt(0))).append(c.substring(1))
             .append("</label><input id='").append(c).append("' name='").append(c)
             .append("' type='").append(c.equals("correo") ? "email" : "text")
             .append("' value=\"").append(esc(d.getOrDefault(c, ""))).append("\">");
        h.append("<button>Guardar</button></form><h2>Aprendices</h2><ul>");
        for (String[] a : lista) {
            String doc = URLEncoder.encode(a[2], StandardCharsets.UTF_8);
            h.append("<li>").append(esc(a[0] + " " + a[1] + " - " + a[2] + " - Ficha " + a[5]))
             .append(" <a href='/editar?documento=").append(doc).append("'>Editar</a> ")
             .append("<form method='post' action='/eliminar' onsubmit=\"return confirm('¿Eliminar este aprendiz?')\"><input type='hidden' name='original' value=\"")
             .append(esc(a[2])).append("\"><button>Eliminar</button></form></li>");
        }
        return h.append("</ul></main></body></html>").toString();
    }
}
