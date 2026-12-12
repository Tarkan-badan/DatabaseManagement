package org.texttechnologylab.ppr.badan.exception;

/**
*Thrown in case a input is invalid. For example a special character that cant be parsed
*Set Up for the REST Layer
 */
public class InvalidInputException extends RuntimeException{

    /**
     *The exception is created with a description.
     * @param message what exactly went wrong.
     */
    public InvalidInputException(String message){
        super(message);
    }
}


