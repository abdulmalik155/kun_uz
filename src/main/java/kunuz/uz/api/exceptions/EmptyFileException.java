package kunuz.uz.api.exceptions;

public class EmptyFileException extends IllegalArgumentException {
    public EmptyFileException(String s) {
        super(s);
    }
}
