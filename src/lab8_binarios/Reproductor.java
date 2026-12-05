package lab8_binarios;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.SwingUtilities;

public class Reproductor {
    public enum Estado { DETENIDO, REPRODUCIENDO, PAUSADO }

    private final Runnable alTerminar;
    private Clip clip;
    private Cancion actual;
    private volatile Estado estado = Estado.DETENIDO;

    public Reproductor(Runnable alTerminar) {
        this.alTerminar = alTerminar;
    }

    public void cargar(Cancion cancion)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        cerrar();
        try (AudioInputStream entrada = abrirComoPCM(cancion.getArchivo())) {
            clip = AudioSystem.getClip();
            clip.addLineListener(this::alCambiarLinea);
            clip.open(entrada);
        }
        actual = cancion;
    }

    public void play() {
        if (clip == null || estado == Estado.REPRODUCIENDO) {
            return;
        }
        estado = Estado.REPRODUCIENDO;
        clip.start();
    }

    public void pausar() {
        if (estado == Estado.REPRODUCIENDO) {
            estado = Estado.PAUSADO;
            clip.stop();
        }
    }

    public void detener() {
        estado = Estado.DETENIDO;
        if (clip != null) {
            clip.stop();
            clip.setFramePosition(0);
        }
    }

    public void cerrar() {
        detener();
        if (clip != null) {
            clip.close();
        }
        clip = null;
        actual = null;
    }

    private void alCambiarLinea(LineEvent e) {
        if (e.getType() == LineEvent.Type.STOP && estado == Estado.REPRODUCIENDO) {
            estado = Estado.DETENIDO;
            ((Clip) e.getLine()).setFramePosition(0);
            SwingUtilities.invokeLater(alTerminar);
        }
    }

    public int getPosicion() {
        return clip == null ? 0 : (int) (clip.getMicrosecondPosition() / 1_000_000);
    }

    public void setPosicion(int segundos) {
        if (clip != null) {
            clip.setMicrosecondPosition(segundos * 1_000_000L);
        }
    }

    public Cancion getActual() { return actual; }
    public Estado getEstado()  { return estado; }

    public static int calcularDuracion(File archivo) throws IOException, UnsupportedAudioFileException {
        AudioFileFormat formato = AudioSystem.getAudioFileFormat(archivo);
        long frames = formato.getFrameLength();
        float frecuencia = formato.getFormat().getFrameRate();
        if (frames <= 0 || frecuencia <= 0) {
            throw new UnsupportedAudioFileException("No se pudo calcular la duración");
        }
        return Math.round(frames / frecuencia);
    }

    private static AudioInputStream abrirComoPCM(File archivo) throws IOException, UnsupportedAudioFileException {
        AudioInputStream original = AudioSystem.getAudioInputStream(archivo);
        AudioFormat f = original.getFormat();
        if (f.getEncoding() == AudioFormat.Encoding.PCM_SIGNED && f.getSampleSizeInBits() <= 16) {
            return original;
        }
        AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, f.getSampleRate(), 16,
                f.getChannels(), f.getChannels() * 2, f.getSampleRate(), false);
        return AudioSystem.getAudioInputStream(pcm, original);
    }
}
