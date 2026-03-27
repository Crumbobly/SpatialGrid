package ru.algo.spatial.exception;

public class AlreadyExistException extends SpatialGridException {

    public AlreadyExistException(String message) {
        super(message);
    }

    public AlreadyExistException() {
        super("Object already exist");
    }

}
