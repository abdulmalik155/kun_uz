package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.ArticleFilterDTOForModerator;
import kunuz.uz.api.dto.request.ArticleFilterDTOForPublisher;
import kunuz.uz.api.dto.request.ArticleListDTO;
import kunuz.uz.api.dto.request.ArticleRequestDTO;
import kunuz.uz.api.dto.request.profile.ArticleFilterDTO;
import kunuz.uz.api.dto.response.*;
import kunuz.uz.api.entity.ArticleEntity;
import kunuz.uz.api.enums.ArticleStatus;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.exceptions.AppBadException;
import kunuz.uz.api.exceptions.ArticleNotFoundException;
import kunuz.uz.api.exceptions.TooManyRequestException;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.mapper.article.ArticleFullMapper;
import kunuz.uz.api.mapper.article.ArticleShortMapper;
import kunuz.uz.api.repository.custom.classes.ArticleCustomRepository;
import kunuz.uz.api.repository.interfaces.ArticleRepository;
import kunuz.uz.api.util.ArticleUtil;
import kunuz.uz.api.util.LanguageUtil;
import kunuz.uz.api.util.PaginationUtil;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ArticleService {

    @Autowired
    private ArticleRepository repository;

    @Autowired
    private ArticleUtil util;

    @Autowired
    private ArticleCategoryService categoryService;

    @Autowired
    private ArticleSectionService sectionService;

    @Autowired
    private ProfileRoleService roleService;

    @Autowired
    private ArticleTagService tagService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private RegionService regionService;

    @Autowired
    private ProfileService profileService;

    @Autowired
    private ArticleCustomRepository customRepository;

    @Transactional(rollbackFor = {RuntimeException.class})
    public ArticleResponseDTO create(ArticleRequestDTO dto) {
        Long moderatorId = SecurityUtil.currentUserId();
        ArticleEntity newArticle = util.toEntity(dto, new ArticleEntity());
        Language language = LanguageUtil.currentLang();
        newArticle.setLanguage(language);
        newArticle.setModeratorId(moderatorId);
        repository.save(newArticle);
        categoryService.create(newArticle.getId(), dto.getCategoryList());
        sectionService.create(newArticle.getId(), dto.getSectionList());
        tagService.create(newArticle.getId(), dto.getTagList());
        ArticleResponseDTO response = util.toDto(newArticle);
        return response;
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public ArticleResponseDTO update(UUID articleId, ArticleRequestDTO dto) {
        ArticleEntity existing = getOrThrow(articleId);
        Long profileId = SecurityUtil.currentUserId();
        if (!existing.getModeratorId().equals(profileId)) {
            throw new UnauthorizedProfileException("Unauthorized moderator");
        }
        ArticleEntity updated = util.toEntity(dto, existing);
        updated.setUpdatedBy(profileId);
        updated.setUpdatedDate(LocalDateTime.now());
        ArticleEntity saved = repository.save(updated);
        categoryService.merge(articleId, dto.getCategoryList());
        sectionService.merge(articleId, dto.getSectionList());
        tagService.merge(articleId, dto.getTagList());
        ArticleResponseDTO response = util.toDto(saved);
        return response;
    }


    public ArticleEntity getOrThrow(UUID id) {
        return repository.findByIdVisibleTrue(id)
                .orElseThrow(
                        () -> new ArticleNotFoundException("Article not found")
                );
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public String delete(UUID articleId) {
        //gotta save who deleted the article
        //and
        Long articleModeratorId = getOrThrow(articleId).getModeratorId();
        if (!articleModeratorId.equals(SecurityUtil.currentUserId()))
            throw new UnauthorizedProfileException("Unauthorized moderator");
        repository.updateVisibleById(articleId);
        return "Successfully deleted";
    }

    public String changeStatusById(UUID articleId, ArticleStatus status) {
        ArticleEntity existing = getOrThrow(articleId);
        Long publisherId = SecurityUtil.currentUserId();

        if (existing.getPublisherId() != null && !existing.getPublisherId().equals(publisherId)) {
            throw new IllegalArgumentException("Only the one who published it can change it's status");
        }
        if (existing.getModeratorId().equals(publisherId)) {
            throw new IllegalArgumentException("Even if moderator also has publisher role he/she can't publish it at the same time");
        }
        if (existing.getPublishedDate() == null && status.equals(ArticleStatus.NOT_PUBLISHED)) {
            throw new IllegalArgumentException("It's already in not published status(it was not published at all)");
        }
        if (status.equals(ArticleStatus.PUBLISHED) && (existing.getPublishedDate() != null && existing.getStatus().equals(status))) {
            throw new IllegalArgumentException("Kallavaram! it's already published");
        }
        if (status.equals(ArticleStatus.PUBLISHED) && existing.getPublishedDate() == null && existing.getStatus().equals(ArticleStatus.NOT_PUBLISHED)) {
            existing.setPublishedDate(LocalDateTime.now());
        }
        existing.setStatus(status);
        existing.setPublisherId(publisherId);
        repository.save(existing);
        return "Status is changed successfully";
    }

    public Page<ArticleShortInfo> getBySectionId(int page, int size, Integer sectionId) {
        PaginationUtil.check(page, size);
        page--;
        PageRequest request = PageRequest.of(page, size, Sort.by("publishedDate").descending());
        Language language = LanguageUtil.currentLang();
        Page<ArticleShortMapper> entities = repository.findLastNBySectionId(sectionId, language, request);
        return new PageImpl<>(toShortInfoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    public Page<ArticleShortInfo> getLast12Except(ArticleListDTO dto) {
        PageRequest request = PageRequest.of(0, 12, Sort.by("publishedDate").descending());
        Language language = LanguageUtil.currentLang();
        Page<ArticleShortMapper> entities = repository.findLast12Except(dto.getArticleIds(), language, request);
        return new PageImpl<>(toShortInfoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    public Page<ArticleShortInfo> getByCategoryId(int page, int size, Integer categoryId) {
        PaginationUtil.check(page, size);
        page--;
        PageRequest request = PageRequest.of(page, size, Sort.by("publishedDate").descending());
        Language language = LanguageUtil.currentLang();
        Page<ArticleShortMapper> entities = repository.findLastNByCategoryId(categoryId, language, request);
        return new PageImpl<>(toShortInfoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    public Page<ArticleFullInfo> findLastNByRegionId(int size, Integer regionId) {
        PageRequest request = PageRequest.of(0, size, Sort.by("publishedDate").descending());
        Language language = LanguageUtil.currentLang();
        Page<ArticleFullMapper> fullInfoPage = repository.findLastNByRegionId(regionId, language, request);
        List<UUID> articleIdList = new LinkedList<>();
        for (ArticleFullMapper articleFullMapper : fullInfoPage.getContent()) {
            articleIdList.add(articleFullMapper.getId());
        }
        Map<UUID, RegionShortDTO> regionShortDTOMap = regionService.getAllByArticleIdList(articleIdList, language);
        Map<UUID, List<CategoryShortDTO>> categoryShortDTOMap = categoryService.findAllByArticleIdListAndLang(articleIdList, language);
        Map<UUID, List<SectionShortDTO>> sectionShortDTOMap = sectionService.findAllByArticleIdListAndLang(articleIdList, language);
        Map<UUID, List<TagShortDTO>> tagShortDTOMap = tagService.getAllDTOByArticleIdList(articleIdList);
        List<ArticleFullInfo> result = toFullInfoList(fullInfoPage.getContent());
        for (ArticleFullInfo info : result) {
            UUID articleId = info.getId();
            info.setRegion(regionShortDTOMap.get(articleId));
            info.setCategoryList(categoryShortDTOMap.get(articleId));
            info.setSectionList(sectionShortDTOMap.get(articleId));
            info.setTagList(tagShortDTOMap.get(articleId));
        }
        return new PageImpl<>(result, fullInfoPage.getPageable(), fullInfoPage.getTotalElements());
    }

    public List<ArticleFullInfo> toFullInfoList(List<ArticleFullMapper> fullMapperList) {
        List<ArticleFullInfo> result = new LinkedList<>();
        for (ArticleFullMapper articleFullMapper : fullMapperList) {
            ArticleFullInfo info = new ArticleFullInfo();
            info.setId(articleFullMapper.getId());
            info.setTitle(articleFullMapper.getTitle());
            info.setDescription(articleFullMapper.getDescription());
            info.setContent(articleFullMapper.getContent());
            info.setSharedCount(articleFullMapper.getSharedCount());
            info.setViewCount(articleFullMapper.getViewCount());
            info.setPublishedDate(articleFullMapper.getPublishedDate());
            info.setLikeCount(articleFullMapper.getLikeCount());
            result.add(info);
        }
        return result;
    }

    public ArticleFullInfo getByIdAndLang(UUID articleId) {
        Language language = LanguageUtil.currentLang();
        ArticleEntity existing = getOrThrow(articleId);
        if (!existing.getLanguage().equals(language)) {
            throw new AppBadException("Given article is not in chosen language");
        }
        UUID entityId = existing.getId();
        ArticleFullInfo info = new ArticleFullInfo();
        info.setId(entityId);
        info.setTitle(existing.getTitle());
        info.setDescription(existing.getDescription());
        info.setContent(existing.getContent());
        info.setSharedCount(existing.getSharedCount());
        info.setRegion(regionService.getByArticleId(entityId, language));
        info.setCategoryList(categoryService.findAllByArticleIdAndLang(entityId, language));
        info.setSectionList(sectionService.findAllByArticleIdAndLang(entityId, language));
        info.setViewCount(existing.getViewCount());
        info.setLikeCount(existing.getLikeCount());
        info.setPublishedDate(existing.getPublishedDate());
        info.setTagList(tagService.getAllDTOByArticleId(entityId));
        info.setModerator(profileService.getByIdShort(existing.getModeratorId(), ProfileRole.ROLE_MODERATOR));
        return info;
    }

    public Page<ArticleShortInfo> getByTagName(int page, int size, String tagName) {
        PaginationUtil.check(page, size);
        page--;
        PageRequest request = PageRequest.of(page, size, Sort.by("publishedDate").descending());
        Language language = LanguageUtil.currentLang();
        Page<ArticleShortMapper> entities = repository.findLastNByTagName(tagName.trim(), language, request);
        return new PageImpl<>(toShortInfoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    private ArticleShortInfo toShortInfo(ArticleShortMapper mapper) {
        ArticleShortInfo shortInfo = new ArticleShortInfo();
        shortInfo.setId(mapper.getId());
        shortInfo.setTitle(mapper.getTitle());
        shortInfo.setDescription(mapper.getDescription());
//        shortInfo.setImage(mapper.getImage().toResponseDTO());
        shortInfo.setPublishedDate(mapper.getPublishedDate());
        shortInfo.setViewCount(mapper.getViewCount());
        return shortInfo;
    }

    private List<ArticleShortInfo> toShortInfoList(List<ArticleShortMapper> mapperList) {
        List<ArticleShortInfo> shortInfoList = new LinkedList<>();
        for (ArticleShortMapper mapper : mapperList) {
            ArticleShortInfo info = toShortInfo(mapper);
            shortInfoList.add(info);
        }
        return shortInfoList;
    }

    public Page<ArticleShortInfo> getLast4BySectionId(UUID articleId, Integer sectionId) {
        PageRequest request = PageRequest.of(0, 4, Sort.by("publishedDate").descending());
        Language language = LanguageUtil.currentLang();
        Page<ArticleShortMapper> entities = repository.findLast4BySectionIdExcept(sectionId, articleId, language, request);
        return new PageImpl<>(toShortInfoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public void incrementViewIfUnique(UUID articleId, String clientIp) {
        String key = "article:view:" + articleId + ":" + clientIp;
        try {
            boolean saved = redisService.saveIfAbsent(key, LocalDateTime.now().toString(), Duration.ofHours(24));
            if (!saved) {
                return;
            }
        } catch (RedisConnectionFailureException e) {
            e.printStackTrace();
            System.out.println("Iye exceptionku bu incrementViewIfUnique : RedisConnectionFailureException");
            throw new RuntimeException("Something went wrong :(", e);
        }

        int updated = repository.increaseViewCount(articleId);
        if (updated == 0) {
            redisService.delete(key);
        }
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public void incrementShareCount(UUID articleId, String clientIp) {
        String key = "article:share:" + articleId + ":" + clientIp;

        try {
            String sharedCountStr = redisService.get(key);
            if (sharedCountStr != null) {
                if (Long.parseLong(sharedCountStr) == 5) {
                    throw new TooManyRequestException("Sharing is temporarily not allowed");
                }
            }
            redisService.increment(key, Duration.ofHours(1));
        } catch (RedisConnectionFailureException e) {
            e.printStackTrace();
            System.out.println("Iye exceptionku bu incrementShareCount : RedisConnectionFailureException");
            throw new RuntimeException("Something went wrong :(", e);
        }
        int updated = repository.increaseShareCount(articleId);
        if (updated == 0) {
            redisService.delete(key);
        }
    }

    public List<ArticleShortInfo> get4MostReadExcept(UUID articleId) {
        Language language = LanguageUtil.currentLang();
        List<ArticleShortMapper> shortMapperList = repository.find4MostReadExcept(articleId, language);
        List<ArticleShortInfo> resultList = new LinkedList<>();
        for (ArticleShortMapper mapper : shortMapperList) {
            ArticleShortInfo shortInfo = new ArticleShortInfo();
            shortInfo.setId(mapper.getId());
            shortInfo.setTitle(mapper.getTitle());
            shortInfo.setDescription(mapper.getDescription());
            shortInfo.setPublishedDate(mapper.getPublishedDate());
            shortInfo.setViewCount(mapper.getViewCount());
            resultList.add(shortInfo);
        }
        return resultList;
    }

    public Page<ArticleShortInfo> filterForSimpleUsers(ArticleFilterDTO filterDTO, int page, int size) {
        PaginationUtil.check(page,size);
        page--;
        Language language = LanguageUtil.currentLang();
        Page<Object[]> result = customRepository.filter(filterDTO,page,size, language);
        return new PageImpl<>(toShortInfoFromEntityList(result.getContent()), result.getPageable(), result.getTotalElements());
    }

    public Page<ArticleShortInfo> filterForModerator(ArticleFilterDTOForModerator filterDTO, int page, int size) {
        PaginationUtil.check(page,size);
        page--;
        Language language = LanguageUtil.currentLang();
        Page<Object[]> result = customRepository.filterForModerator(filterDTO,page,size, language);
        return new PageImpl<>(toShortInfoFromEntityList(result.getContent()), result.getPageable(), result.getTotalElements());
    }

    public Page<ArticleShortInfo> filterForPublisher(ArticleFilterDTOForPublisher filterDTO, int page, int size) {
        PaginationUtil.check(page,size);
        page--;
        Language language = LanguageUtil.currentLang();
        Page<Object[]> result = customRepository.filterForPublisher(filterDTO,page,size, language);
        return new PageImpl<>(toShortInfoFromEntityList(result.getContent()), result.getPageable(), result.getTotalElements());
    }
//SELECT a.id, a.title, a.description, a.imageId, a.publishedDate, COALESCE(a.viewCount, 0)
    private ArticleShortInfo toShortInfo(Object[] objects) {
        ArticleShortInfo shortInfo = new ArticleShortInfo();
        shortInfo.setId((UUID) objects [0]);
        shortInfo.setTitle((String) objects [1]);
        shortInfo.setDescription((String) objects [2]);
//        shortInfo.setImage(entity.getImage().toResponseDTO());
        shortInfo.setPublishedDate((LocalDateTime) objects [4]);
        shortInfo.setViewCount((Long) objects [5]);
        return shortInfo;
    }

    private List<ArticleShortInfo> toShortInfoFromEntityList(List<Object[]> entityList) {
        List<ArticleShortInfo> shortInfoList = new LinkedList<>();
        for (Object[] objects : entityList) {
            ArticleShortInfo info = toShortInfo(objects);
            shortInfoList.add(info);
        }
        return shortInfoList;
    }
}
