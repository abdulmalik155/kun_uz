package kunuz.uz.api.exceptions.section;

public class SectionExistsException extends IllegalArgumentException{
    public SectionExistsException(String message){
        super(message);
    }
}
