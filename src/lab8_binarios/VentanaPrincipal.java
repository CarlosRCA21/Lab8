package lab8_binarios;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

public class VentanaPrincipal extends JFrame {
    private final ListaReproduccion lista = new ListaReproduccion(new File("playlist.dat"));
    private final Reproductor reproductor = new Reproductor(this::alTerminarCancion);

    private final JList<Cancion> jlista = new JList<Cancion>(lista) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getModel().getSize() == 0) {
                g.setColor(Color.GRAY);
                g.drawString("Lista vacía: presiona Add para agregar canciones", 10, 22);
            }
        }
    };
    private final PanelPortada portada = new PanelPortada(280);
    private final JLabel lblTitulo = new JLabel();
    private final JLabel lblDetalle = new JLabel();
    private final JLabel lblTiempo = new JLabel("0:00");
    private final JLabel lblTotal = new JLabel("0:00");
    private final JLabel lblResumen = new JLabel();
    private final JLabel lblEstado = new JLabel();
    private final JSlider barra = new JSlider(0, 0, 0);
    private final JCheckBox chkContinua = new JCheckBox("Reproducción continua", true);
    private final JFileChooser selectorAudio = new JFileChooser();

    private final JButton btnPlay   = crearBoton("Play",   "Reproducir o reanudar (Espacio)", this::reproducir);
    private final JButton btnPause  = crearBoton("Pause",  "Pausar (Espacio)", this::pausar);
    private final JButton btnStop   = crearBoton("Stop",   "Detener y volver al inicio", this::detener);
    private final JButton btnAdd    = crearBoton("Add",    "Agregar una canción desde tu computadora", this::agregar);
    private final JButton btnSelect = crearBoton("Select", "Cargar la canción marcada (Enter o doble clic)", this::seleccionar);
    private final JButton btnRemove = crearBoton("Remove", "Eliminar la canción marcada (Supr)", this::eliminar);

    private boolean moviendoBarra;

    public VentanaPrincipal() {
        super("Reproductor de Música");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        raiz.add(crearPanelLista(), BorderLayout.WEST);
        raiz.add(crearPanelReproductor(), BorderLayout.CENTER);
        raiz.add(lblEstado, BorderLayout.SOUTH);
        setContentPane(raiz);

        configurarEventos();
        cargarLista();
        mostrar(null);

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        new Timer(250, e -> actualizarBarra()).start();
    }

    private JButton crearBoton(String texto, String ayuda, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setToolTipText(ayuda);
        boton.setFocusable(false);
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    private JPanel crearPanelLista() {
        jlista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jlista.setCellRenderer(new RenderCancion());
        JScrollPane scroll = new JScrollPane(jlista);
        scroll.setPreferredSize(new Dimension(320, 380));

        JPanel botones = new JPanel(new GridLayout(1, 3, 6, 0));
        botones.add(btnAdd);
        botones.add(btnSelect);
        botones.add(btnRemove);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Lista de reproducción"));
        panel.add(lblResumen, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelReproductor() {
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 18f));
        lblDetalle.setForeground(Color.GRAY);
        barra.setFocusable(false);
        chkContinua.setFocusable(false);
        chkContinua.setToolTipText("Al terminar una canción, sigue con la próxima de la lista");

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.add(lblTitulo);
        info.add(lblDetalle);

        JPanel progreso = new JPanel(new BorderLayout(6, 0));
        progreso.add(lblTiempo, BorderLayout.WEST);
        progreso.add(barra, BorderLayout.CENTER);
        progreso.add(lblTotal, BorderLayout.EAST);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        controles.add(btnPlay);
        controles.add(btnPause);
        controles.add(btnStop);
        controles.add(chkContinua);

        JPanel abajo = new JPanel(new BorderLayout(0, 8));
        abajo.add(info, BorderLayout.NORTH);
        abajo.add(progreso, BorderLayout.CENTER);
        abajo.add(controles, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Reproductor"));
        panel.add(portada, BorderLayout.CENTER);
        panel.add(abajo, BorderLayout.SOUTH);
        return panel;
    }

    private void configurarEventos() {
        selectorAudio.setFileFilter(new FileNameExtensionFilter("Audio (WAV, AIFF, AU)", "wav", "aif", "aiff", "au"));

        jlista.addListSelectionListener(e -> refrescar());
        jlista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    seleccionarYReproducir();
                }
            }
        });

        barra.addChangeListener(e -> {
            lblTiempo.setText(Cancion.formatear(barra.getValue()));
            if (!moviendoBarra && !barra.getValueIsAdjusting()) {
                reproductor.setPosicion(barra.getValue());
            }
        });

        jlista.getInputMap().put(KeyStroke.getKeyStroke("SPACE"), "none");
        atajo("SPACE", this::alternarPlayPausa);
        atajo("ENTER", this::seleccionarYReproducir);
        atajo("DELETE", this::eliminar);
    }

    private void atajo(String tecla, Runnable accion) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), tecla);
        getRootPane().getActionMap().put(tecla, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }

    private void reproducir() {
        if (reproductor.getActual() == null) {
            seleccionar();
        }
        reproductor.play();
        refrescar();
    }

    private void pausar() {
        reproductor.pausar();
        refrescar();
    }

    private void detener() {
        reproductor.detener();
        actualizarBarra();
        refrescar();
    }

    private void alternarPlayPausa() {
        if (reproductor.getEstado() == Reproductor.Estado.REPRODUCIENDO) {
            pausar();
        } else {
            reproducir();
        }
    }

    private void alTerminarCancion() {
        int siguiente = lista.indexOf(reproductor.getActual()) + 1;
        if (chkContinua.isSelected() && siguiente > 0 && siguiente < lista.size()) {
            jlista.setSelectedIndex(siguiente);
            seleccionarYReproducir();
        } else {
            actualizarBarra();
            refrescar();
        }
    }

    private void agregar() {
        if (selectorAudio.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selectorAudio.getSelectedFile();
        try {
            int duracion = Reproductor.calcularDuracion(archivo);
            Cancion nueva = FormularioCancion.mostrar(this, archivo, duracion);
            if (nueva != null) {
                lista.addElement(nueva);
                jlista.setSelectedValue(nueva, true);
                guardarLista();
            }
        } catch (UnsupportedAudioFileException ex) {
            error("Formato no soportado. Usa archivos WAV, AIFF o AU.");
        } catch (IOException ex) {
            error("No se pudo leer el archivo: " + ex.getMessage());
        }
    }

    private void seleccionar() {
        Cancion marcada = jlista.getSelectedValue();
        if (marcada == null) {
            return;
        }
        try {
            reproductor.cargar(marcada);
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException ex) {
            error("No se pudo cargar la canción: " + ex.getMessage());
        }
        mostrar(reproductor.getActual());
    }

    private void seleccionarYReproducir() {
        seleccionar();
        if (reproductor.getActual() != null) {
            reproducir();
        }
    }

    private void eliminar() {
        Cancion marcada = jlista.getSelectedValue();
        if (marcada == null || JOptionPane.showConfirmDialog(this,
                "¿Eliminar \"" + marcada.getNombre() + "\" de la lista?", "Remove",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        if (marcada == reproductor.getActual()) {
            reproductor.cerrar();
            mostrar(null);
        }
        int indice = jlista.getSelectedIndex();
        lista.removeElement(marcada);
        if (!lista.isEmpty()) {
            jlista.setSelectedIndex(Math.min(indice, lista.size() - 1));
        }
        guardarLista();
        refrescar();
    }

    private void mostrar(Cancion c) {
        boolean hay = c != null;
        lblTitulo.setText(hay ? c.getNombre() : "Ninguna canción cargada");
        lblDetalle.setText(hay ? c.getArtista() + "  ·  " + c.getGenero() : "Elige una canción de la lista");
        lblTotal.setText(Cancion.formatear(hay ? c.getDuracion() : 0));
        portada.mostrar(hay ? c.getRutaImagen() : null);

        moviendoBarra = true;
        barra.setMaximum(hay ? c.getDuracion() : 0);
        barra.setValue(0);
        moviendoBarra = false;
        refrescar();
    }

    private void actualizarBarra() {
        if (!barra.getValueIsAdjusting()) {
            moviendoBarra = true;
            barra.setValue(reproductor.getPosicion());
            moviendoBarra = false;
        }
    }

    private void refrescar() {
        Reproductor.Estado estado = reproductor.getEstado();
        boolean haySeleccion = !jlista.isSelectionEmpty();
        boolean hayCargada = reproductor.getActual() != null;

        btnPlay.setEnabled(estado != Reproductor.Estado.REPRODUCIENDO && (hayCargada || haySeleccion));
        btnPause.setEnabled(estado == Reproductor.Estado.REPRODUCIENDO);
        btnStop.setEnabled(estado != Reproductor.Estado.DETENIDO);
        btnSelect.setEnabled(haySeleccion);
        btnRemove.setEnabled(haySeleccion);
        barra.setEnabled(hayCargada);

        lblResumen.setText(lista.size() + " canciones  ·  " + Cancion.formatear(lista.duracionTotal()) + " en total");
        lblEstado.setText(textoEstado(estado));
        jlista.repaint();
    }

    private String textoEstado(Reproductor.Estado estado) {
        Cancion actual = reproductor.getActual();
        if (actual == null) {
            return "Consejo: doble clic en una canción para reproducirla  ·  Espacio = Play/Pause  ·  Supr = Remove";
        }
        return switch (estado) {
            case REPRODUCIENDO -> "Reproduciendo: " + actual;
            case PAUSADO -> "En pausa: " + actual;
            case DETENIDO -> "Detenido: " + actual;
        };
    }

    private void cargarLista() {
        try {
            int omitidas = lista.cargar();
            if (omitidas > 0) {
                JOptionPane.showMessageDialog(this, omitidas + " canción(es) se quitaron porque su archivo ya no existe.");
                guardarLista();
            }
        } catch (IOException ex) {
            error("No se pudo leer la lista guardada: " + ex.getMessage());
        }
    }

    private void guardarLista() {
        try {
            lista.guardar();
        } catch (IOException ex) {
            error("No se pudo guardar la lista: " + ex.getMessage());
        }
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private class RenderCancion extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean seleccionada, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionada, foco);
            Cancion c = (Cancion) valor;
            String marca = c == reproductor.getActual() ? "♪ " : "";
            setText(String.format("<html><b>%s%d. %s</b><br>%s · %s · %s</html>",
                    marca, indice + 1, c.getNombre(), c.getArtista(), c.getGenero(), c.getDuracionTexto()));
            setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            return this;
        }
    }
}
