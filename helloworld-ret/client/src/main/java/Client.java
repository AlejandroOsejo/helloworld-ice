import Demo.Response;
import java.net.InetAddress;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        java.util.List<String> extraArgs = new java.util.ArrayList<>();

        try (com.zeroc.Ice.Communicator communicator = com.zeroc.Ice.Util.initialize(args, "config.client", extraArgs)) {
            Demo.PrinterPrx service = Demo.PrinterPrx
                    .checkedCast(communicator.propertyToProxy("Printer.Proxy"));

            if (service == null) {
                throw new Error("Invalid proxy");
            }

            // Obtener username y hostname
            String username = System.getProperty("user.name");
            String hostname = InetAddress.getLocalHost().getHostName();

            Scanner scanner = new Scanner(System.in);
            String message;

            System.out.println("Cliente iniciado. Escriba mensajes (o 'exit' para salir):");

            // Ciclo hasta que usuario escriba "exit"
            while (true) {
                System.out.print("> ");
                message = scanner.nextLine();

                if (message.equalsIgnoreCase("exit")) {
                    break; // salir del ciclo
                }

                // Prefijar username y hostname
                String fullMessage = username + ":" + hostname + ":" + message;

                // Llamada al servidor
                Response response = service.printString(fullMessage);

                // Mostrar respuesta
                System.out.println("Respuesta del server: " + response.value + ", " + response.responseTime);
            }

            System.out.println("Cliente finalizado.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
