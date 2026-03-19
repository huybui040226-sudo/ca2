import javax.swing.*;

public class LoginForm {
    public static void main(String[] args) {
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();

        Object[] fields = {"Username:", user, "Password:", pass};

        int option = JOptionPane.showConfirmDialog(null, fields, "Login", JOptionPane.OK_CANCEL_OPTION);

        try {
            if (option == JOptionPane.OK_OPTION) {
                if (AuthService.login(user.getText(), new String(pass.getPassword()))) {
                    new ChatClient(user.getText());
                } else {
                    int r = JOptionPane.showConfirmDialog(null, "Đăng ký?", "No account", JOptionPane.YES_NO_OPTION);
                    if (r == JOptionPane.YES_OPTION) {
                        AuthService.register(user.getText(), new String(pass.getPassword()));
                        JOptionPane.showMessageDialog(null, "Đăng ký thành công!");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}