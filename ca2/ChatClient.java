import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ChatClient {

    JFrame frame = new JFrame("Chat App");
    JPanel chatPanel = new JPanel();
    DefaultListModel<String> userModel = new DefaultListModel<>();
    JList<String> userList = new JList<>(userModel);

    JTextField field = new JTextField();
    String currentUser;
    String selectedUser = "";

    PrintWriter out;

    public ChatClient(String username) {
        this.currentUser = username;

        try {
            Socket socket = new Socket("localhost", 1234);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            out = new PrintWriter(socket.getOutputStream(), true);
            out.println(username);

            frame.setLayout(new BorderLayout());

            // ===== LEFT USER LIST =====
            userList.setPreferredSize(new Dimension(120, 0));
            userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            userList.addListSelectionListener(e -> {
                selectedUser = userList.getSelectedValue();
                chatPanel.removeAll();
                chatPanel.revalidate();
                chatPanel.repaint();
            });

            frame.add(new JScrollPane(userList), BorderLayout.WEST);

            // ===== CHAT PANEL =====
            chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
            JScrollPane scroll = new JScrollPane(chatPanel);
            frame.add(scroll, BorderLayout.CENTER);

            // ===== INPUT =====
            JPanel bottom = new JPanel(new BorderLayout());
            JButton sendBtn = new JButton("Send");

            bottom.add(field, BorderLayout.CENTER);
            bottom.add(sendBtn, BorderLayout.EAST);

            frame.add(bottom, BorderLayout.SOUTH);

            sendBtn.addActionListener(e -> sendMsg());
            field.addActionListener(e -> sendMsg());

            // ===== RECEIVE =====
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {

                        if (msg.startsWith("USER_LIST:")) {
                            updateUserList(msg.substring(10));
                        } else {
                            handleMessage(msg);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

            frame.setSize(500, 500);
            frame.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void updateUserList(String users) {
        SwingUtilities.invokeLater(() -> {
            userModel.clear();
            for (String u : users.split(",")) {
                if (!u.equals(currentUser)) {
                    userModel.addElement(u);
                }
            }
        });
    }

    void handleMessage(String msg) {
        String sender = msg.split(":")[0];

        if (sender.equals(selectedUser) || sender.equals(currentUser)) {
            addMessage(msg, sender.equals(currentUser));
        }
    }

    void sendMsg() {
        if (selectedUser.isEmpty()) return;

        String msg = field.getText();
        if (msg.isEmpty()) return;

        out.println(selectedUser + ":" + msg);
        addMessage(msg, true);

        field.setText("");
    }

    String getTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return LocalTime.now().format(formatter);
    }

    void addMessage(String msg, boolean isMe) {
        JPanel panel = new JPanel(new FlowLayout(
                isMe ? FlowLayout.RIGHT : FlowLayout.LEFT));

        JPanel bubble = new JPanel();
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));

        JLabel text = new JLabel("<html><p style='width: 150px'>" + msg + "</p></html>");
        text.setOpaque(true);
        text.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));

        JLabel time = new JLabel(getTime());
        time.setFont(new Font("Arial", Font.PLAIN, 10));
        time.setForeground(Color.GRAY);

        if (isMe) {
            text.setBackground(new Color(0, 132, 255));
            text.setForeground(Color.WHITE);
        } else {
            text.setBackground(Color.LIGHT_GRAY);
        }

        bubble.add(text);
        bubble.add(time);

        panel.add(bubble);
        chatPanel.add(panel);

        chatPanel.revalidate();
    }

    public static void main(String[] args) {
        String username = JOptionPane.showInputDialog("Nhập username:");
        new ChatClient(username);
    }
}