package lab8_binarios;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;

public class Cancion {
    private final String nombre;
    private final String artista;
    private final String genero;
    private final String rutaAudio;
    private final String rutaImagen;
    private final int duracion;

    public Cancion(String nombre, String artista, String genero,
                   String rutaAudio, String rutaImagen, int duracion) {
        this.nombre = nombre;
        this.artista = artista;
        this.genero = genero;
        this.rutaAudio = rutaAudio;
        this.rutaImagen = rutaImagen;
        this.duracion = duracion;
    }

    public void escribir(DataOutputStream out) throws IOException {
        out.writeUTF(nombre);
        out.writeUTF(artista);
        out.writeUTF(genero);
        out.writeUTF(rutaAudio);
        out.writeUTF(rutaImagen);
        out.writeInt(duracion);
    }

    public static Cancion leer(DataInputStream in) throws IOException {
        String nombre = in.readUTF();
        String artista = in.readUTF();
        String genero = in.readUTF();
        String rutaAudio = in.readUTF();
        String rutaImagen = in.readUTF();
        int duracion = in.readInt();
        return new Cancion(nombre, artista, genero, rutaAudio, rutaImagen, duracion);
    }

    public static String formatear(int segundos) {
        return String.format("%d:%02d", segundos / 60, segundos % 60);
    }

    public String getDuracionTexto() {
        return formatear(duracion);
    }

    public File getArchivo() {
        return new File(rutaAudio);
    }

    public String getNombre()     { return nombre; }
    public String getArtista()    { return artista; }
    public String getGenero()     { return genero; }
    public String getRutaImagen() { return rutaImagen; }
    public int getDuracion()      { return duracion; }

    @Override
    public String toString() {
        return nombre + " - " + artista;
    }
}
