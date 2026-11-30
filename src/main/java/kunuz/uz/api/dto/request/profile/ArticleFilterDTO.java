package kunuz.uz.api.dto.request.profile;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ArticleFilterDTO {
    private String title;
    private Integer regionId;
    private Integer categoryId;
    private LocalDate publishedDateFrom;
    private LocalDate publishedDateTo;
}
