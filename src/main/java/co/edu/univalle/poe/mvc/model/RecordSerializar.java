package co.edu.univalle.poe.mvc.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class RecordSerializar {
    private static final Path RUTA_RECORD = Path.of(
            System.getProperty("user.dir"),
            "src", "main", "java", "co", "edu", "univalle", "poe", "mvc", "model", "datos",
            "record.ser").toAbsolutePath().normalize();
    private ObjectOutputStream escritor;
    //private ObjectInputStream lector;

    public void serializarObjeto(RecordJugador recordJugador){

        try {
            escritor = new ObjectOutputStream(Files.newOutputStream(RUTA_RECORD));
            escritor.writeObject(recordJugador);
            escritor.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public RecordJugador desarializarObjeto(){

        try (InputStream entrada = Files.newInputStream(RUTA_RECORD);
            ObjectInputStream lector = new ObjectInputStream(entrada))
            {
            Object object = lector.readObject();
            if(object instanceof RecordJugador recordJugador){
                return recordJugador;
            }
            throw new IOException("El archivo no es RecordJuegador");

        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

    }
}
