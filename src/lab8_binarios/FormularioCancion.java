package lab8_binarios;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class FormularioCancion {
    private static final String[] GENEROS = {
        "Pop", "Rock", "Reggaetón", "Hip Hop", "Electrónica", "Jazz",
        "Clásica", "Salsa", "Bachata", "Regional", "Otro"
    };

    private FormularioCancion() { }

    public static Cancion mostrar(Component padre, File audio, int duracion) {
        String base = audio.getName().replaceFirst("\\.[^.]+$", "");
        String[] partes = base.split(" - ", 2);
        boolean conArtista = partes.length == 2;

        JTextField txtNombre = new JTextField(conArtista ? partes[1] : base, 22);
        JTextField txtArtista = new JTextField(conArtista ? partes[0] : "");
        JComboBox<String> cboGenero = new JComboBox<>(GENEROS);
        cboGenero.setEditable(true);

        JTextField txtImagen = new JTextField(buscarPortada(audio, base));
        txtImagen.setEditable(false);
        PanelPortada vista = new PanelPortada(130);
        vista.mostrar(txtImagen.getText());

        JButton btnImagen = new JButton("Buscar...");
        btnImagen.addActionListener(e -> {
            JFileChooser selector = new JFileChooser(audio.getParentFile());
            selector.setFileFilter(new FileNameExtensionFilter("Imágenes", ImageIO.getReaderFileSuffixes()));
            if (selector.showOpenDialog(padre) == JFileChooser.APPROVE_OPTION) {
                txtImagen.setText(selector.getSelectedFile().getAbsolutePath());
                vista.mostrar(txtImagen.getText());
            }
        });

        JPanel filaImagen = new JPanel(new BorderLayout(4, 0));
        filaImagen.add(txtImagen, BorderLayout.CENTER);
        filaImagen.add(btnImagen, BorderLayout.EAST);

        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 2));
        campos.add(new JLabel("Nombre de la canción:"));
        campos.add(txtNombre);
        campos.add(new JLabel("Artista:"));
        campos.add(txtArtista);
        campos.add(new JLabel("Género musical:"));
        campos.add(cboGenero);
        campos.add(new JLabel("Imagen del álbum:"));
        campos.add(filaImagen);
        campos.add(new JLabel("Duración: " + Cancion.formatear(duracion) + "   (" + audio.getName() + ")"));

        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.add(campos, BorderLayout.CENTER);
        panel.add(vista, BorderLayout.EAST);

        while (JOptionPane.showConfirmDialog(padre, panel, "Agregar canción",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(padre, "El nombre de la canción es obligatorio.");
                continue;
            }
            return new Cancion(nombre,
                    textoODefecto(txtArtista.getText(), "Desconocido"),
                    textoODefecto(String.valueOf(cboGenero.getSelectedItem()), "Otro"),
                    audio.getAbsolutePath(), txtImagen.getText(), duracion);
        }
        return null;
    }

    private static String textoODefecto(String texto, String defecto) {
        String limpio = texto == null ? "" : texto.trim();
        return limpio.isEmpty() ? defecto : limpio;
    }

    private static String buscarPortada(File audio, String base) {
        String[] candidatos = {base + ".jpg", base + ".png", "cover.jpg", "cover.png", "folder.jpg"};
        for (String nombre : candidatos) {
            File imagen = new File(audio.getParentFile(), nombre);
            if (imagen.isFile()) {
                return imagen.getAbsolutePath();
            }
        }
        return "";
    }
}
