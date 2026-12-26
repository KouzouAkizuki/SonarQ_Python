import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests del contrato CLI de Main
 */
class MainExitCodeTest {

    private static final PrintStream STDERR_NULO = new PrintStream(new ByteArrayOutputStream());

    private static int ejecutar(String... args) {
        return Main.run(args, new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8), STDERR_NULO);
    }

    private static Path archivoTemporal(String nombre, String contenido) throws Exception {
        Path dir = Files.createTempDirectory("sonarq-main-test");
        Path archivo = dir.resolve(nombre);
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
        archivo.toFile().deleteOnExit();
        dir.toFile().deleteOnExit();
        return archivo;
    }

    @Test void sin_args_retorna_exit_2() {
        assertEquals(2, ejecutar(), "Main sin argumentos debe retornar 2");
    }

    @Test void demasiados_args_retorna_exit_2() {
        assertEquals(2, ejecutar("a.py", "b.py"), "Main con más de un argumento debe retornar 2");
    }

    @Test void archivo_inexistente_retorna_exit_2() {
        assertEquals(2, ejecutar("archivo_que_no_existe_12345.py"),
                "Main con archivo ilegible/inexistente debe retornar 2");
    }

    @Test void archivo_limpio_retorna_exit_0() throws Exception {
        Path limpio = archivoTemporal("limpio.py", """
                def suma(a, b):
                    return a + b
                """);
        assertEquals(0, ejecutar(limpio.toString()),
                "Main sobre un archivo sin issues CRITICAL/HIGH debe retornar 0");
    }

    @Test void archivo_con_issue_critical_retorna_exit_1() throws Exception {
        Path critico = archivoTemporal("critico.py", """
                import os
                os.remove(input('ruta: '))
                """);
        assertEquals(1, ejecutar(critico.toString()),
                "Main sobre un archivo con issue CRITICAL/HIGH debe retornar 1");
    }

    @Test void archivo_con_sintaxis_invalida_retorna_exit_0_e_imprime_error() throws Exception {
        Path roto = archivoTemporal("roto.py", """
                def suma(a, b)
                    return a + b
                """);
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int codigo = Main.run(new String[]{roto.toString()},
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
        assertEquals(0, codigo,
                "Con error de sintaxis Main conserva el comportamiento histórico: retorna 0");
        assertTrue(err.toString(StandardCharsets.UTF_8).contains("[Error"),
                "Con error de sintaxis debe imprimir el diagnóstico de error en stderr");
    }
}