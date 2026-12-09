package kunuz.uz.api.exceptions;

public class AccessForbiddenException extends IllegalArgumentException {
    public AccessForbiddenException(String unauthorizedToMakeChanges) {
        super(unauthorizedToMakeChanges);
    }
}
