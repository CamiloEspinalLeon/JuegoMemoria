package co.edu.univalle.poe.mvc.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Guarda y carga la partida en un archivo binario (partida.ser). */
public class RecordSerializar {
    private static final Path RUTA_PARTIDA = Path.of(
            System.getProperty("user.dir"),
            "src", "main", "java", "co", "edu", "univalle", "poe", "mvc", "model", "datos",
            "partida.ser").toAbsolutePath().normalize();

    /** Guarda el estado actual de la partida. */
    public void serializarObjeto(EstadoPartida estado) throws IOException {
        if (estado == null) {
            throw new IOException("No hay estado de partida para guardar.");
        }
        estado.validar();
        Path carpeta = RUTA_PARTIDA.getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }
        /** try-with-resources cierra los flujos solo. */
        try (OutputStream salida = Files.newOutputStream(RUTA_PARTIDA);
             ObjectOutputStream escritor = new ObjectOutputStream(salida)) {
            escritor.writeObject(estado);
        }
    }

    /** Lee el archivo guardado y revisa que sí sea un EstadoPartida válido. */
    public EstadoPartida deserializarObjeto() throws IOException, ClassNotFoundException {
        if (!Files.exists(RUTA_PARTIDA)) {
            throw new IOException("No hay una partida guardada");
        }
        try (InputStream entrada = Files.newInputStream(RUTA_PARTIDA);
             ObjectInputStream lector = new ObjectInputStream(entrada)) {
            Object object = lector.readObject();
            if (object instanceof EstadoPartida estado) {
                estado.validar();
                return estado;
            }
            throw new IOException("El archivo guardado no contiene un EstadoPartida válido.");
        }
    }

    public boolean existePartidaGuardada() {
        return Files.exists(RUTA_PARTIDA);
    }
}
