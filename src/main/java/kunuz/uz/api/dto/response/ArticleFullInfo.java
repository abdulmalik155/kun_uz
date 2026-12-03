package kunuz.uz.api.dto.response;


import kunuz.uz.api.mapper.region.RegionShort;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class ArticleFullInfo {
    private UUID id;

    private String title;

    private String description;

    private String content;

    private Long sharedCount;

    private RegionShortDTO region;

    private List<CategoryShortDTO> categoryList;

    private String categoryJson;

    private List<SectionShortDTO> sectionList;

    private String sectionJson;

    private LocalDateTime publishedDate;

    private Long viewCount;

    private Long likeCount;

    private List<TagShortDTO> tagList;

    private String tagJson;

    private ProfileShortDTO moderator;
}
