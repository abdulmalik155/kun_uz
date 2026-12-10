package kunuz.uz.api.exceptions;

public class TooManyRequestException extends IllegalArgumentException {
    public TooManyRequestException(String sharingIsTemporarilyNotAllowed) {
        super(sharingIsTemporarilyNotAllowed);
    }
}
