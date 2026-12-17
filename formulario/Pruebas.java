import java.net.URI;
import java.net.http.*;
import java.nio.file.*;

public class Pruebas {
    static final HttpClient cliente = HttpClient.newHttpClient();
    static int fallos = 0;

    public static void main(String[] args) throws Exception {
        App.archivo = Files.createTempDirectory("pruebas").resolve("datos.tsv");
        App.main(args);
        String ana = "nombres=Ana&apellidos=Ruiz&documento=123&correo=ana%40correo.co&ficha=3311662";

        caso("CP-01 Registro válido", "/", ana, 200, "Registro guardado");
        caso("CP-02 Campo obligatorio vacío", "/", ana.replace("nombres=Ana", "nombres="), 400, "obligatorio");
        caso("CP-03 Correo inválido", "/", ana.replace("ana%40correo.co", "juan%40"), 400, "formato");
        caso("CP-04 Texto demasiado largo", "/", ana.replace("Ana", "a".repeat(200)), 400, "máximo");
        caso("CP-05 Documento duplicado", "/", ana, 400, "ya está registrado");
        caso("CP-06 Caracteres especiales", "/", ana.replace("Ana", "%3Cscript%3E").replace("123", "456"), 200, "&lt;script&gt;");
        caso("CP-07 Editar aprendiz", "/", ana.replace("Ana", "Maria") + "&original=123", 200, "Maria Ruiz");
        caso("CP-08 Eliminar aprendiz", "/eliminar", "original=123", 200, "Aprendiz eliminado");

        caso("CP-09 Documento con símbolos (H-01)", "/", ana.replace("123", "%23%23%23"), 400, "solo admite");

        System.out.println("Fallos: " + fallos);
        System.exit(fallos == 0 ? 0 : 1);
    }

    static void caso(String nombre, String ruta, String cuerpo, int codigo, String texto) throws Exception {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create("http://localhost:8080" + ruta))
            .POST(HttpRequest.BodyPublishers.ofString(cuerpo)).build();
        HttpResponse<String> r = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        boolean paso = r.statusCode() == codigo && r.body().contains(texto);
        if (!paso) fallos++;
        System.out.println((paso ? "PASÓ   " : "FALLÓ  ") + nombre + " (HTTP " + r.statusCode() + ")");
    }
}
