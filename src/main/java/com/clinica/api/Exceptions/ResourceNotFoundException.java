package com.clinica.api.Exceptions;


// Se lanza cuando un recurso no esta
public class ResourceNotFoundException extends RuntimeException {

      public ResourceNotFoundException(String message) {
        super(message);
    }
}
