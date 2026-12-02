package br.edu.rpginventario;

import br.edu.rpginventario.repository.ItemRepository;
import br.edu.rpginventario.service.InventarioService;
import br.edu.rpginventario.view.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Mantém o tema padrão caso o tema do sistema não esteja disponível.
            }

            ItemRepository repository = new ItemRepository(Path.of("data", "itens.csv"));
            InventarioService service = new InventarioService(repository);
            MainFrame frame = new MainFrame(service);
            frame.setVisible(true);
        });
    }
}
