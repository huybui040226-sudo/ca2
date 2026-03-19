import java.net.*;
import java.io.*;
import java.util.*;

public class ChatServer {

    static Map<String, PrintWriter> clients = new HashMap<>();

    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(1234);
            System.out.println("Server running...");

            while (true) {
                Socket socket = server.accept();
                new Thread(() -> handle(socket)).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void broadcastUserList() {
        String users = String.join(",", clients.keySet());

        for (PrintWriter pw : clients.values()) {
            pw.println("USER_LIST:" + users);
        }
    }

    static void handle(Socket socket) {
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            String user = in.readLine();
            clients.put(user, out);

            System.out.println("User connect: " + user);

            broadcastUserList(); // cập nhật danh sách

            String msg;

            while ((msg = in.readLine()) != null) {

                if (!msg.contains(":")) continue;

                String[] parts = msg.split(":", 2);
                String to = parts[0].trim();
                String content = parts[1].trim();

                if (clients.containsKey(to)) {
                    clients.get(to).println(user + ": " + content);
                }
            }

        } catch (Exception e) {
            System.out.println("Client disconnected");
        }
    }
}