package id.cloudkos.ui;

import id.cloudkos.config.DatabaseConfig;
import id.cloudkos.config.DatabaseDataSource;
import java.awt.EventQueue;
import javax.sql.DataSource;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/** Titik masuk aplikasi desktop Cloud Kos berbasis Java Swing. */
public final class CloudKosSwingApplication {
    private CloudKosSwingApplication() {
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException exception) {
                java.util.logging.Logger.getLogger(CloudKosSwingApplication.class.getName())
                        .log(java.util.logging.Level.WARNING, "Tampilan sistem tidak tersedia; memakai tampilan standar.", exception);
            }
            SwingTheme.install();
            try {
                DataSource dataSource = new DatabaseDataSource(DatabaseConfig.load());
                AppContext context = new AppContext(dataSource);
                new CloudKosFrame(context).setVisible(true);
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(
                        null,
                        exception.getMessage(),
                        "Cloud Kos tidak dapat dibuka",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
