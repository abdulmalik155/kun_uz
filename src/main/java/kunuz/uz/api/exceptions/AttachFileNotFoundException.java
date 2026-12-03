package kunuz.uz.api.exceptions;

public class AttachFileNotFoundException extends RuntimeException {
    public AttachFileNotFoundException(String fileNotFound) {
        super(fileNotFound);
    }
}
