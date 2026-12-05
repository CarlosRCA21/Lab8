package lab8_binarios;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import javax.swing.DefaultListModel;

public class ListaReproduccion extends DefaultListModel<Cancion> {
    private final File archivo;

    public ListaReproduccion(File archivo) {
        this.archivo = archivo;
    }

    public int duracionTotal() {
        int total = 0;
        for (int i = 0; i < size(); i++) {
            total += get(i).getDuracion();
        }
        return total;
    }

    public void guardar() throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(archivo)))) {
            out.writeInt(size());
            for (int i = 0; i < size(); i++) {
                get(i).escribir(out);
            }
        }
    }

    public int cargar() throws IOException {
        clear();
        if (!archivo.exists()) {
            return 0;
        }
        int omitidas = 0;
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(archivo)))) {
            int total = in.readInt();
            for (int i = 0; i < total; i++) {
                Cancion c = Cancion.leer(in);
                if (c.getArchivo().isFile()) {
                    addElement(c);
                } else {
                    omitidas++;
                }
            }
        }
        return omitidas;
    }
}
