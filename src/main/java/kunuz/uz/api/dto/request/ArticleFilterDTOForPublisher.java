package kunuz.uz.api.dto.request;

import kunuz.uz.api.enums.ArticleStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ArticleFilterDTOForPublisher {
    private String title;
    private Integer regionId;
    private Integer categoryId;
    private LocalDate createdDateFrom;
    private LocalDate createdDateTo;
    private LocalDate publishedDateFrom;
    private LocalDate publishedDateTo;
    private ArticleStatus status;
    private Long moderatorId;
    private Long publisherId;
}
