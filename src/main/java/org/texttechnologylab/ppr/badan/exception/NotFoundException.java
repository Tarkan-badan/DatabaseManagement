package org.texttechnologylab.ppr.badan.exception;

/**
Thrown in case a object could not be found. For example a speaker, speech or a given ID.
Set Up for the REST Layer
 */


public class NotFoundException extends RuntimeException{
    /**
    *The exception is created with a description.
    * @param message what exactly went wrong.
     */

    public NotFoundException(String message) {
        super (message);
    }
}
