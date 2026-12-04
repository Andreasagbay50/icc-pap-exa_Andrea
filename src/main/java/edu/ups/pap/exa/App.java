package edu.ups.pap.exa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class App {
    private App() {}

    public static void main(String[] args) throws IOException {
        RegistroAuditoria auditoria = new RegistroAuditoria(
                new RegistroCorreo(new RegistroBase()));
        ServicioRegistro servicio = new ServicioRegistro(auditoria);
        List<String> notificaciones = new ArrayList<>();
        servicio.suscribir(solicitud -> notificaciones.add(solicitud.codigo()));

        System.out.printf("%-8s %-11s %s%n", "Código", "Obtenido", "Esperado");
        for (Caso caso : cargarSolicitudes()) {
            boolean resultado = servicio.registrar(caso.solicitud());
            System.out.printf("%-8s %-11s %s%n", caso.solicitud().codigo(),
                    resultado, caso.aceptada());
        }
        System.out.println("Solicitudes notificadas: " + notificaciones);
        System.out.println("Historial: " + auditoria.historial());
    }

    static List<Caso> cargarSolicitudes() throws IOException {
        InputStream archivo = App.class.getResourceAsStream("/solicitudes.csv");
        if (archivo == null) {
            throw new IOException("Falta solicitudes.csv");
        }

        try (var lector = new BufferedReader(
                new InputStreamReader(archivo, StandardCharsets.UTF_8))) {
            lector.readLine();
            List<Caso> casos = new ArrayList<>();
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] campos = linea.split(",", -1);
                if (campos.length != 3 || !(campos[2].equals("true") || campos[2].equals("false"))) {
                    throw new IOException("Fila inválida en solicitudes.csv");
                }
                casos.add(new Caso(new Solicitud(campos[0], campos[1]), Boolean.parseBoolean(campos[2])));
            }
            return List.copyOf(casos);
        }
    }

    record Caso(Solicitud solicitud, boolean aceptada) {}
}
