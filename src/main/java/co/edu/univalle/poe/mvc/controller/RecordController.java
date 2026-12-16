package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.Estado;
import co.edu.univalle.poe.mvc.model.Record;
import co.edu.univalle.poe.mvc.model.RecordJugador;
import co.edu.univalle.poe.mvc.model.RecordSerializar;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.List;

public class RecordController {
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtPuntaje;

    private Record record;
    private Estado estado;
    public RecordController(){
     record = new Record();
    }

    @FXML
    public void guardarDatos(){

        //Validar que los datos esten bien diligenciados

        //estado = record.saveRecord(txtNombre.getText(),Integer.parseInt(txtPuntaje.getText()));
        estado = record.saveVariousRecord(txtNombre.getText(),Integer.parseInt(txtPuntaje.getText()));

        mostrarMensaje(estado, "");
    }

    private void mostrarMensaje(Estado estado, String salida){
        Alert alerta;
        switch(estado){
            case GUARDADO_OK:
                alerta = new Alert(Alert.AlertType.INFORMATION);
                alerta.setTitle("Guardado exitoso");
                alerta.setHeaderText("Datos Guardados");
                alerta.setContentText("Se han guardado el nombre y puntaje");
                alerta.showAndWait();
                limpiarTextField();

                break;
            case GUARDADO_ERROR:

                alerta = new Alert(Alert.AlertType.ERROR);
                alerta.setTitle("Error al guardar los datos");
                alerta.setHeaderText("Datos NO Guardados");
                alerta.setContentText("Se ha presentado una falla al guardar el archivo");
                alerta.showAndWait();
                limpiarTextField();
                break;
            case CARGADO_ERROR:
                break;

            case MOSTRAR_REGISTRO:
                alerta = new Alert(Alert.AlertType.INFORMATION);
                alerta.setTitle("Guardado exitoso");
                alerta.setHeaderText("JUGADORES Y PUNTAJE");
                alerta.setContentText(salida);
                alerta.showAndWait();
                limpiarTextField();

                break;
        }
    }
    @FXML
    public void cargarDatos(){
        /*RecordJugador recordJugador=record.loadRecord();
        txtNombre.setText(recordJugador.getNombre());
        txtPuntaje.setText(Integer.toString(recordJugador.getPuntaje()));*/
        List<RecordJugador> registros = record.loadVariousRecord();
        String salida = "Jugador - Puntaje";

        for(RecordJugador recordJugador : registros){
            salida += "\n" + recordJugador.getNombre()+" - " + recordJugador.getPuntaje();


        }
        mostrarMensaje(Estado.MOSTRAR_REGISTRO, salida);
    }



    private void limpiarTextField(){
        txtNombre.clear();
        txtPuntaje.clear();
    }
    @FXML
    public void guardarDatosSerializable(){

       RecordJugador recordJugador = new RecordJugador(txtNombre.getText().strip(),Integer.parseInt(txtPuntaje.getText().strip()) );
        RecordSerializar recordSerializar = new RecordSerializar();
        recordSerializar.serializarObjeto(recordJugador);
        limpiarTextField();
    }
    @FXML
    public void cargarDatosSerializable(){

        RecordSerializar recordSerializar = new RecordSerializar();
        RecordJugador recordJugador = recordSerializar.desarializarObjeto();
        txtNombre.setText(recordJugador.getNombre());
        txtPuntaje.setText(String.valueOf(recordJugador.getPuntaje()) );


    }

    }
