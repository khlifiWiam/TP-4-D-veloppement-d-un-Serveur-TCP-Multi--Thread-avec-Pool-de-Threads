# TP 4 — Serveur TCP Multi-Thread avec Pool de Threads

## Structure du projet
```
tp4/
└── src/
    ├── MultiThreadServer.java   (classe principale)
    └── ClientHandler.java       (gestion d'un client, Runnable)
```

## Compilation
Depuis le dossier `src/` :
```bash
javac *.java
```

## Exécution du serveur
```bash
java MultiThreadServer
```
Le serveur affiche :
```
=== Serveur démarré sur le port 5000 ===
Pool de threads : 5 threads
En attente de connexions...
```

## Test avec Telnet
Ouvrir une ou plusieurs fenêtres CMD et taper :
```bash
telnet localhost 5000
```

Puis envoyer des messages :

| Message envoyé | Réponse du serveur                      |
|-----------------|------------------------------------------|
| hello           | Bonjour client !                         |
| time            | Date et heure actuelles : 03/07/2026 ... |
| bye             | Connexion fermée (puis Telnet se ferme)  |
| autre chose     | Message reçu : autre chose               |

## Comportement attendu

- Chaque client est traité par un thread du pool (`pool-1-thread-X`), affiché dans la console du serveur.
- Le serveur peut gérer jusqu'à 5 clients **en parallèle** (taille du pool fixe).
- Un 6ᵉ client se connecte mais sa requête reste en file d'attente tant qu'aucun thread ne se libère.
- Quand un client envoie `bye`, **seule sa connexion** est fermée ; le serveur continue de tourner et d'accepter d'autres clients.
- La console affiche, pour chaque événement :
  - L'adresse IP du client à la connexion
  - Le nom du thread qui le traite
  - Chaque message reçu
  - La fermeture de connexion

### Exemple de sortie console
```
Client connecté : 127.0.0.1
Threads actifs : 0 / 5
Thread pool-1-thread-1 traite le client 127.0.0.1
Message reçu de 127.0.0.1 (pool-1-thread-1) : hello
Message reçu de 127.0.0.1 (pool-1-thread-1) : time
Message reçu de 127.0.0.1 (pool-1-thread-1) : bye
Connexion fermée avec 127.0.0.1 (thread pool-1-thread-1)
```

## Points clés du code

**MultiThreadServer.java**
- `ServerSocket` sur le port 5000
- `Executors.newFixedThreadPool(5)` : pool fixe de 5 threads
- Boucle infinie `while (true)` avec `serverSocket.accept()` (bloquant)
- Chaque client accepté est soumis au pool via `pool.submit(new ClientHandler(socket))`, ce qui rend le serveur non bloquant vis-à-vis des autres clients

**ClientHandler.java**
- `implements Runnable`
- Lit les messages ligne par ligne via `BufferedReader`
- Logique de réponse selon le message (`hello`, `time`, `bye`, sinon écho)
- `bye` : envoie "Connexion fermée", sort de la boucle, ferme uniquement **ce** socket (le `try-with-resources` + `finally` garantissent la fermeture propre sans affecter le `ServerSocket` principal)
