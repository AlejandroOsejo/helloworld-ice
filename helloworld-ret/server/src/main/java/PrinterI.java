import Demo.Response;
import com.zeroc.Ice.Current;
import java.net.*;
import java.io.*;
import java.util.*;

public class PrinterI implements Demo.Printer {

    @Override
    public Response printString(String s, Current current) {
        long start = System.currentTimeMillis(); // inicio métrica

        // Separar username:hostname:mensaje
        String[] parts = s.split(":", 3); 
        String userHost = parts[0] + ":" + parts[1];
        String message = parts.length > 2 ? parts[2].trim() : "";

        Response response;

        try {
            // --- 2a: Número entero positivo ---
            int n = Integer.parseInt(message);
            if (n > 0) {
                String fibonacciSeries = fibonacci(n);
                List<Integer> factors = primeFactors(n);

                System.out.println(userHost + " -> Fibonacci(" + n + "): " + fibonacciSeries);

                response = new Response(0, "Factores primos de " + n + ": " + factors);
                long end = System.currentTimeMillis();
                Server.logRequest(end - start); // registrar métrica
                return response;
            }
        } catch (NumberFormatException e) {
            // No es número, seguimos con otros casos
        }

        // --- 2b: listifs ---
        if (message.startsWith("listifs")) {
            try {
                Enumeration<NetworkInterface> nets = NetworkInterface.getNetworkInterfaces();
                StringBuilder sb = new StringBuilder();
                while (nets.hasMoreElements()) {
                    NetworkInterface netint = nets.nextElement();
                    sb.append(netint.getName()).append(" - ").append(netint.getDisplayName()).append("\n");
                }

                System.out.println(userHost + " -> Interfaces de red:\n" + sb);
                response = new Response(0, sb.toString());
            } catch (Exception ex) {
                response = new Response(1, "Error obteniendo interfaces: " + ex.getMessage());
            }
            long end = System.currentTimeMillis();
            Server.logRequest(end - start);
            return response;
        }

        // --- 2c: listports <IPv4> ---
        if (message.startsWith("listports")) {
            String[] tokens = message.split("\\s+");
            if (tokens.length < 2) {
                response = new Response(1, "Uso: listports <IPv4>");
            } else {
                String ip = tokens[1];
                StringBuilder sb = new StringBuilder();
                try {
                    for (int port = 1; port <= 1024; port++) { // escaneo básico 1-1024
                        try (Socket socket = new Socket()) {
                            socket.connect(new InetSocketAddress(ip, port), 50);
                            sb.append("Puerto abierto: ").append(port).append("\n");
                        } catch (IOException ignored) {}
                    }

                    String result = sb.length() > 0 ? sb.toString() : "No se encontraron puertos abiertos";
                    System.out.println(userHost + " -> Puertos en " + ip + ":\n" + result);
                    response = new Response(0, result);
                } catch (Exception ex) {
                    response = new Response(1, "Error listando puertos: " + ex.getMessage());
                }
            }
            long end = System.currentTimeMillis();
            Server.logRequest(end - start);
            return response;
        }

        // --- 2d: ejecutar comando con prefijo "!" ---
        if (message.startsWith("!")) {
            String command = message.substring(1).trim();
            StringBuilder sb = new StringBuilder();
            try {
                Process p = Runtime.getRuntime().exec(command);
                BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                reader.close();

                System.out.println(userHost + " -> Ejecutando comando: " + command + "\n" + sb);
                response = new Response(0, sb.toString());
            } catch (Exception ex) {
                response = new Response(1, "Error ejecutando comando: " + ex.getMessage());
            }
            long end = System.currentTimeMillis();
            Server.logRequest(end - start);
            return response;
        }

        // Caso por defecto: mensaje normal
        System.out.println(userHost + " -> Mensaje: " + message);
        response = new Response(0, "Server response: " + message);

        long end = System.currentTimeMillis();
        Server.logRequest(end - start);

        return response;
    }

    // Serie Fibonacci hasta n términos
    private String fibonacci(int n) {
        StringBuilder sb = new StringBuilder();
        int a = 0, b = 1;
        for (int i = 0; i < n; i++) {
            sb.append(a);
            if (i < n - 1) sb.append(" ");
            int temp = a + b;
            a = b;
            b = temp;
        }
        return sb.toString();
    }

    // Factores primos de un número
    private List<Integer> primeFactors(int n) {
        List<Integer> factors = new ArrayList<>();
        for (int i = 2; i <= n; i++) {
            while (n % i == 0) {
                factors.add(i);
                n /= i;
            }
        }
        return factors;
    }
}
