package repository;

public class StorageException extends IllegalStateException {
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}