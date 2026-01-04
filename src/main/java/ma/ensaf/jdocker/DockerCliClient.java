package ma.ensaf.jdocker;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.ensaf.jdocker.protocol.RpcRequest;
import ma.ensaf.jdocker.protocol.RpcResponse;

import java.io.*;
import java.net.Socket;
import java.util.Map;
import java.util.UUID;

public class DockerCliClient {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        String host = "127.0.0.1";
        int port = 9090;

        Socket socket = new Socket(host, port);

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

        // Thread qui reçoit toutes les réponses (inclut streaming)
        Thread reader = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    RpcResponse resp = mapper.readValue(line, RpcResponse.class);
                    System.out.println("<< " + line);
                }
            } catch (Exception e) {
                System.out.println("[CLIENT] Disconnected: " + e.getMessage());
            }
        });
        reader.setDaemon(true);
        reader.start();

        // CLI loop
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("[CLIENT] Connected to " + host + ":" + port);

        while (true) {
            System.out.print("jdocker> ");
            String cmd = console.readLine();
            if (cmd == null || cmd.equalsIgnoreCase("exit")) break;

            RpcRequest req = parseCommand(cmd);
            if (req == null) continue;

            out.write(mapper.writeValueAsString(req));
            out.write("\n");
            out.flush();
        }

        socket.close();
        System.out.println("[CLIENT] Closed.");
    }

    // Convertit les commandes texte en requêtes JSON
    private static RpcRequest parseCommand(String cmd) {
        String id = UUID.randomUUID().toString();

        try {
            if (cmd.equals("images")) {
                return new RpcRequest(id, "IMAGE_LIST", Map.of());
            }
            if (cmd.equals("ps")) {
                return new RpcRequest(id, "CONTAINER_LIST", Map.of());
            }
            if (cmd.startsWith("pull ")) {
                // pull ubuntu:latest
                String image = cmd.split("\\s+")[1];
                String[] parts = image.split(":");
                String repo = parts[0];
                String tag = parts.length > 1 ? parts[1] : "latest";
                return new RpcRequest(id, "IMAGE_PULL", Map.of("repo", repo, "tag", tag));
            }
            if (cmd.startsWith("run ")) {
                // run nginx:latest mynginx
                String[] parts = cmd.split("\\s+");
                if (parts.length < 3) {
                    System.out.println("Usage: run <image> <name>");
                    return null;
                }
                return new RpcRequest(id, "CONTAINER_RUN", Map.of("image", parts[1], "name", parts[2]));
            }
            if (cmd.startsWith("stop ")) {
                String cid = cmd.split("\\s+")[1];
                return new RpcRequest(id, "CONTAINER_STOP", Map.of("id", cid));
            }
            if (cmd.startsWith("rm ")) {
                String cid = cmd.split("\\s+")[1];
                return new RpcRequest(id, "CONTAINER_REMOVE", Map.of("id", cid));
            }
            if (cmd.startsWith("logs ")) {
                String cid = cmd.split("\\s+")[1];
                return new RpcRequest(id, "CONTAINER_LOGS_STREAM", Map.of("id", cid));
            }

            System.out.println("Commands: images | ps | pull <repo:tag> | run <image> <name> | stop <id> | rm <id> | logs <id> | exit");
            return null;

        } catch (Exception e) {
            System.out.println("Bad command.");
            return null;
        }
    }
}
