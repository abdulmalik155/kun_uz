package kunuz.uz.api.exceptions;

public class CommentNotFoundException extends IllegalArgumentException {
    public CommentNotFoundException(String commentNotFound) {
        super(commentNotFound);
    }
}
