package com.prueba.PruebaTecSupermercado.exception;

// Excepción para cuando no se encuentra un registro.
public class NotFoundException extends RuntimeException {

    // Guarda el mensaje del error.
    public NotFoundException(String mensaje) {
        super(mensaje);
    }

}
