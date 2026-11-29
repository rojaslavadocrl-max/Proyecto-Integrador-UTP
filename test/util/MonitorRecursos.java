/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Cristhofer Rojas
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import com.sun.management.OperatingSystemMXBean;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.sun.management.OperatingSystemMXBean;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class MonitorRecursos {

    private static final Path ARCHIVO = Paths.get("logs", "monitoreo.csv");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final long INTERVALO_SEG = 5;
    private static final double MB = 1024.0 * 1024.0;

    private static ScheduledExecutorService ejecutor;
    private static volatile String moduloActual = "INICIO";

    private MonitorRecursos() {
    }

    public static synchronized void iniciar() {
        if (ejecutor != null) {
            return;
        }
        ejecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "monitor-recursos");
            t.setDaemon(true);
            return t;
        });
        ejecutor.scheduleAtFixedRate(MonitorRecursos::muestrear, 0, INTERVALO_SEG, TimeUnit.SECONDS);
    }

    public static synchronized void setModulo(String modulo) {
        moduloActual = modulo;
        if (ejecutor != null) {
            ejecutor.execute(MonitorRecursos::muestrear);
        }
    }

    public static synchronized void detener() {
        if (ejecutor != null) {
            ejecutor.shutdown();
            ejecutor = null;
        }
    }

    private static void muestrear() {
        try {
            OperatingSystemMXBean os = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            ThreadMXBean hilos = ManagementFactory.getThreadMXBean();
            Runtime rt = Runtime.getRuntime();

            double cpu = os.getProcessCpuLoad() * 100.0;
            if (cpu < 0) {
                cpu = 0;
            }
            double heapReservado = rt.totalMemory() / MB;
            double heapUsado = (rt.totalMemory() - rt.freeMemory()) / MB;

            String linea = String.format(Locale.US, "%s,%s,%.1f,%.1f,%.1f,%d%n",
                    LocalDateTime.now().format(FORMATO),
                    moduloActual,
                    cpu,
                    heapUsado,
                    heapReservado,
                    hilos.getThreadCount());

            escribir(linea);
        } catch (Exception e) {
            System.out.println("Error en monitoreo: " + e.getMessage());
        }
    }

    private static void escribir(String linea) throws IOException {
        if (!Files.exists(ARCHIVO)) {
            Files.createDirectories(ARCHIVO.getParent());
            String cabecera = "fecha_hora,modulo,cpu_proceso_pct,heap_usado_mb,heap_reservado_mb,hilos"
                    + System.lineSeparator();
            Files.write(ARCHIVO, cabecera.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
        Files.write(ARCHIVO, linea.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}