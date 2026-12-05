package lab8_binarios;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JComponent;

public class PanelPortada extends JComponent {
    private BufferedImage imagen;

    public PanelPortada(int tamano) {
        setPreferredSize(new Dimension(tamano, tamano));
    }

    public void mostrar(String ruta) {
        imagen = null;
        if (ruta != null && !ruta.isEmpty()) {
            try {
                imagen = ImageIO.read(new File(ruta));
            } catch (IOException ignorada) {
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        if (imagen != null) {
            double escala = Math.min((double) w / imagen.getWidth(), (double) h / imagen.getHeight());
            int iw = (int) (imagen.getWidth() * escala);
            int ih = (int) (imagen.getHeight() * escala);
            g2.drawImage(imagen, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
        } else {
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawRect(0, 0, w - 1, h - 1);
            int lado = Math.min(w, h);
            escribirCentrado(g2, "♪", new Font(Font.DIALOG, Font.PLAIN, lado / 3), h / 2);
            escribirCentrado(g2, "Sin portada", new Font(Font.DIALOG, Font.PLAIN, Math.max(11, lado / 18)), h * 3 / 4);
        }
        g2.dispose();
    }

    private void escribirCentrado(Graphics2D g2, String texto, Font fuente, int y) {
        g2.setFont(fuente);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, (getWidth() - fm.stringWidth(texto)) / 2, y + fm.getAscent() / 2);
    }
}
