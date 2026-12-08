package kunuz.uz.api.exceptions.section;

public class SectionNotFoundException extends IllegalArgumentException{
    public SectionNotFoundException(String message){
        super(message);
    }
}
