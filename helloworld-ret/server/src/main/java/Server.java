import java.io.*;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.util.concurrent.atomic.AtomicLong;

public class Server {
    // Contadores para métricas
    private static AtomicLong totalRequests = new AtomicLong(0);
    private static AtomicLong totalResponseTime = new AtomicLong(0);

    public static void main(String[] args) {
        java.util.List<String> extraArgs = new java.util.ArrayList<>();

        try (com.zeroc.Ice.Communicator communicator =
                     com.zeroc.Ice.Util.initialize(args, "config.server", extraArgs)) {
            if (!extraArgs.isEmpty()) {
                System.err.println("too many arguments");
                for (String v : extraArgs) {
                    System.out.println(v);
                }
            }

            com.zeroc.Ice.ObjectAdapter adapter = communicator.createObjectAdapter("Printer");
            com.zeroc.Ice.Object object = new PrinterI();
            adapter.add(object, com.zeroc.Ice.Util.stringToIdentity("SimplePrinter"));
            adapter.activate();

            // Thread para monitorear performance cada 10 segundos
            new Thread(() -> monitorServer()).start();

            communicator.waitForShutdown();
        }
    }

    // Ejecución de comandos del SO (cuidado: seguridad)
    public static void f(String m) {
        String str = null, output = "";
        try {
            Process p = Runtime.getRuntime().exec(m);
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            while ((str = br.readLine()) != null) {
                output += str + System.getProperty("line.separator");
            }
            br.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Para registrar métricas en cada request
    public static void logRequest(long responseTimeMs) {
        totalRequests.incrementAndGet();
        totalResponseTime.addAndGet(responseTimeMs);
    }

    // Hilo que imprime estadísticas cada 10 segundos
    private static void monitorServer() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

        while (true) {
            try {
                long reqs = totalRequests.get();
                long avgRespTime = reqs > 0 ? totalResponseTime.get() / reqs : 0;

                System.out.println("===== MÉTRICAS DEL SERVER =====");
                System.out.println("Requests procesados: " + reqs);
                System.out.println("Tiempo de respuesta promedio: " + avgRespTime + " ms");

                // Memoria usada
                long memUsed = (Runtime.getRuntime().totalMemory()
                        - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
                System.out.println("Memoria usada: " + memUsed + " MB");

                // CPU disponible
                System.out.println("Cores disponibles: " + osBean.getAvailableProcessors());

                System.out.println("================================\n");

                Thread.sleep(10000); // cada 10 seg
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
