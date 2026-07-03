import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * MultiThreadServer : serveur TCP multi-thread avec pool de threads fixe.
 * Écoute sur le port 5000 et délègue chaque client à un thread du pool.
 */
public class MultiThreadServer {

    private static final int PORT = 5000;
    private static final int POOL_SIZE = 5;

    public static void main(String[] args) {

        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("=== Serveur démarré sur le port " + PORT + " ===");
            System.out.println("Pool de threads : " + POOL_SIZE + " threads");
            System.out.println("En attente de connexions...\n");

            while (true) {
                // Bloque jusqu'à ce qu'un client se connecte
                Socket clientSocket = serverSocket.accept();

                String clientIp = clientSocket.getInetAddress().getHostAddress();
                System.out.println("Client connecté : " + clientIp);

                // Affichage du nombre de threads actifs (utile pour le test)
                if (pool instanceof ThreadPoolExecutor tpe) {
                    System.out.println("Threads actifs : " + tpe.getActiveCount()
                            + " / " + POOL_SIZE);
                }

                // Soumet la gestion du client au pool de threads
                pool.submit(new ClientHandler(clientSocket));
            }

        } catch (IOException e) {
            System.err.println("Erreur serveur : " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
}
