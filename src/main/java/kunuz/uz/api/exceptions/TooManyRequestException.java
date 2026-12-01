package kunuz.uz.api.exceptions;

public class TooManyRequestException extends RuntimeException {
    public TooManyRequestException(String sharingIsTemporarilyNotAllowed) {
        super(sharingIsTemporarilyNotAllowed);
    }
}
