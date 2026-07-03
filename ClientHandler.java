import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ClientHandler : gère la communication avec UN client connecté.
 * Chaque instance est exécutée dans un thread du pool (ExecutorService).
 */
public class ClientHandler implements Runnable {

    private final Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        String clientAddress = clientSocket.getInetAddress().getHostAddress();
        String threadName = Thread.currentThread().getName();

        System.out.println("Thread " + threadName + " traite le client " + clientAddress);

        try (
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(
                    clientSocket.getOutputStream(), true)
        ) {
            // Message de bienvenue
            out.println("Bienvenue sur le serveur ! Tapez 'hello', 'time', 'bye' ou tout autre message.");

            String message;
            while ((message = in.readLine()) != null) {
                message = message.trim();

                System.out.println("Message reçu de " + clientAddress + " (" + threadName + ") : " + message);

                if (message.isEmpty()) {
                    continue;
                }

                String response = buildResponse(message);
                out.println(response);

                if (message.equalsIgnoreCase("bye")) {
                    break; // sort de la boucle -> ferme la connexion de CE client uniquement
                }
            }

        } catch (IOException e) {
            System.out.println("Erreur avec le client " + clientAddress + " : " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
                System.out.println("Connexion fermée avec " + clientAddress
                        + " (thread " + threadName + ")");
            } catch (IOException e) {
                System.out.println("Erreur lors de la fermeture du socket : " + e.getMessage());
            }
        }
    }

    /**
     * Détermine la réponse à renvoyer en fonction du message reçu.
     */
    private String buildResponse(String message) {
        switch (message.toLowerCase()) {
            case "hello":
                return "Bonjour client !";
            case "time":
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                return "Date et heure actuelles : " + LocalDateTime.now().format(formatter);
            case "bye":
                return "Connexion fermée";
            default:
                return "Message reçu : " + message;
        }
    }
}
