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
import kunuz.uz.api.exceptions.AccessForbiddenException;
import kunuz.uz.api.exceptions.ArticleNotFoundException;
import kunuz.uz.api.exceptions.TooManyRequestException;
import kunuz.uz.api.mapper.article.ArticleFullMapper;
import kunuz.uz.api.mapper.article.ArticleShortMapper;
import kunuz.uz.api.repository.custom.classes.ArticleCustomRepository;
import kunuz.uz.api.repository.interfaces.ArticleRepository;
import kunuz.uz.api.util.ArticleUtil;
import kunuz.uz.api.util.LanguageUtil;
import kunuz.uz.api.util.PaginationUtil;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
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
    private ArticleCustomRepository customRepository;

    @Autowired
    private MessageSource messageSource;

    @Transactional(rollbackFor = {RuntimeException.class})
    public ArticleResponseDTO create(ArticleRequestDTO dto) {
        Long moderatorId = SecurityUtil.currentUserId();
        log.debug("Create method is being used by moderator with id:{}", moderatorId);
        ArticleEntity newArticle = util.toEntity(dto, new ArticleEntity());
        Language language = LanguageUtil.currentLang();
        newArticle.setLanguage(language);
        newArticle.setModeratorId(moderatorId);
        repository.save(newArticle);
        log.debug("Created article with id:{} by moderator with id:{} update details:{}", newArticle.getId(), moderatorId, dto);
        categoryService.create(newArticle.getId(), dto.getCategoryList());
        log.debug("Saved categories:{} for article with id:{} by moderator with id:{}", dto.getCategoryList(), newArticle.getId(), moderatorId);
        sectionService.create(newArticle.getId(), dto.getSectionList());
        log.debug("Saved sections:{} for article with id:{} by moderator with id:{}", dto.getSectionList(), newArticle.getId(), moderatorId);
        tagService.create(newArticle.getId(), dto.getTagList());
        log.debug("Saved tags:{} for article with id:{} by moderator with id:{}", dto.getTagList(), newArticle.getId(), moderatorId);
        ArticleResponseDTO response = util.toDto(newArticle);
        log.info("Article with id:{} is fully created", newArticle.getId());
        return response;
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public ArticleResponseDTO update(UUID articleId, ArticleRequestDTO dto) {
        ArticleEntity existing = getOrThrow(articleId);
        Long moderatorId = SecurityUtil.currentUserId();
        if (!existing.getModeratorId().equals(moderatorId)) {
            log.warn("Unauthorized moderator with id:{} is calling update method of article api", moderatorId);
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("article.forbidden.profile", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
        log.debug("update() method of article api for article with id:{} and profileId:{} is started", articleId, moderatorId);
        ArticleEntity updated = util.toEntity(dto, existing);
        updated.setUpdatedBy(moderatorId);
        updated.setUpdatedDate(LocalDateTime.now());
        ArticleEntity saved = repository.save(updated);
        log.debug("Updated article with id:{} is updated by profile with id:{} update details:{}", saved.getId(), moderatorId, dto);
        categoryService.merge(articleId, dto.getCategoryList());
        log.debug("Updated categories:{} for article with id:{} by moderator with id:{}", dto.getCategoryList(), existing.getId(), moderatorId);
        sectionService.merge(articleId, dto.getSectionList());
        log.debug("Updated sections:{} for article with id:{} by moderator with id:{}", dto.getSectionList(), existing.getId(), moderatorId);
        tagService.merge(articleId, dto.getTagList());
        log.debug("Updated tags:{} for article with id:{} by moderator with id:{}", dto.getTagList(), existing.getId(), moderatorId);
        ArticleResponseDTO response = util.toDto(saved);
        log.info("Article with id:{} is fully updated", existing.getId());
        return response;
    }


    public ArticleEntity getOrThrow(UUID id) {
        Optional<ArticleEntity> optional = repository.findByIdVisibleTrue(id);
        if (optional.isEmpty()) {
            log.warn("Article with id:{} is not found", id);
            throw new ArticleNotFoundException(
                    messageSource
                            .getMessage("article.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
        return optional.get();
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public void delete(UUID articleId) {
        log.debug("Delete method of article api for article with id:{} is started", articleId);
        ArticleEntity entity = getOrThrow(articleId);
        Long moderatorId = entity.getModeratorId();
        Long publisherId = entity.getPublisherId();
        Long currentProfileId = SecurityUtil.currentUserId();
        if (!moderatorId.equals(currentProfileId)) {
            if (!publisherId.equals(currentProfileId)) {
                log.warn("Unauthorized user with id:{} is calling delete method of article api", currentProfileId);
                throw new AccessForbiddenException(
                        messageSource
                                .getMessage("article.forbidden.profile", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
                );
            }
        }
        repository.updateVisibleById(articleId, currentProfileId, LocalDateTime.now());
        log.info("Article with id:{} is deleted(visible=false) by moderator with id:{}", articleId, currentProfileId);
    }


    @Transactional(rollbackFor = {RuntimeException.class})
    public void changeStatusById(UUID articleId, ArticleStatus status) {
        Long publisherId = SecurityUtil.currentUserId();
        log.debug("changeStatusById() method of article api for article with id:{} is started by profile with id:{} ", articleId, publisherId);
        Optional<ArticleShortMapper> optional = repository.findByIdAndVisibleTrue(articleId);
        if (optional.isEmpty()) {
            log.warn("Article with id:{} not found", articleId);
            throw new ArticleNotFoundException(
                    messageSource
                            .getMessage("article.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        ArticleShortMapper existing = optional.get();

        List<ProfileRole> rolesOfPublisher = roleService.getAllByProfileId(publisherId);
        boolean hasPublisherRole = rolesOfPublisher.contains(ProfileRole.ROLE_PUBLISHER);
        if (existing.getPublisherId() != null && !existing.getPublisherId().equals(publisherId) && hasPublisherRole) {
            log.warn("Publisher with id:{} is not the publisher of article with id:{}", publisherId, articleId);
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("article.status.change.not.owner", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        if (existing.getModeratorId().equals(publisherId) && !hasPublisherRole) {
            log.warn("Moderator with id:{} can't publish the article because he/she is a moderator", publisherId);
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("article.publish.not.allowed", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        if (existing.getPublishedDate() == null && status.equals(ArticleStatus.NOT_PUBLISHED)) {
            log.warn("Publisher with id:{} trying to unpublish not published article with id:{}", publisherId, articleId);
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("article.already.not.published", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        if (status.equals(ArticleStatus.PUBLISHED) && (existing.getPublishedDate() != null && existing.getStatus().equals(status))) {
            log.warn("Publisher with id:{} trying to publish already published article with id:{}", publisherId, articleId);
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("article.already.published", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        if (status.equals(ArticleStatus.PUBLISHED) && (existing.getPublishedDate() == null || existing.getStatus().equals(ArticleStatus.NOT_PUBLISHED))) {
            repository.updateStatusById(status, publisherId, LocalDateTime.now(), articleId);
        } else {
            repository.updateStatusById(status, publisherId, null, articleId);
        }
        log.info("Status of article with id:{} is changed to:{} by publisher with id:{}", articleId, status.name(), publisherId);
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public void incrementViewIfUnique(UUID articleId, String clientIp) {
        Long userId = SecurityUtil.currentUserId();
        log.debug("incrementViewIfUnique() method of article api for article with id:{} and clientIp:{} is started", articleId, getClientIpOrUserId(userId, clientIp));
        String key = "article:view:" + articleId + ":" + getClientIpOrUserId(userId, clientIp);
        try {
            boolean saved = redisService.saveIfAbsent(key, LocalDateTime.now().toString(), Duration.ofHours(24));
            if (!saved) {
                return;
            }
        } catch (RedisConnectionFailureException e) {
            log.error("Failed to check/save unique view key in Redis for articleId={}, skipping view increment. Reason:{}", articleId, e.getMessage());
            return;
        }

        int updated = repository.increaseViewCount(articleId);
        if (updated == 0) {
            try {
                redisService.delete(key);
            } catch (Exception e) {
                log.warn("Failed to rollback Redis view key={} after articleId={} was not found", key, articleId, e);
            }
        }
    }

    private String getClientIpOrUserId(Long userId, String clientIp) {
        return userId == null ? clientIp : String.valueOf(userId);
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public void incrementShareCount(UUID articleId, String clientIp) {
        Long userId = SecurityUtil.currentUserId();
        log.debug("incrementShaerCount() method of article api for article with id:{} anc clientIp:{} is started", articleId, getClientIpOrUserId(userId, clientIp));
        String key = "article:share:" + articleId + ":" + getClientIpOrUserId(userId, clientIp);

        try {
            String sharedCountStr = redisService.get(key);
            if (sharedCountStr != null) {
                if (Long.parseLong(sharedCountStr) == 5) {
                    log.warn("Client with ip:{} made too many requests to share the article with id:{}", getClientIpOrUserId(userId, clientIp), articleId);
                    throw new TooManyRequestException(
                            messageSource
                                    .getMessage("article.share.too.many.requests", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
                    );
                }
            }
            redisService.increment(key, Duration.ofHours(1));
        } catch (RedisConnectionFailureException e) {
            log.error("Failed to check/save share key in Redis for articleId={}, skipping sharing. Reason:{}", articleId, e.getMessage());
            return;
        }
        int updated = repository.increaseShareCount(articleId);
        if (updated == 0) {
            try {
                redisService.delete(key);
            } catch (Exception e) {
                log.warn("Failed to rollback Redis view key={} after articleId={} was not found", key, articleId, e);
            }
        }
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

    public Page<ArticleFullInfo> findLastNByRegionId(int limit, Integer regionId) {
        PageRequest request = PageRequest.of(0, limit, Sort.by("publishedDate").descending());
        Language language = LanguageUtil.currentLang();
        Page<ArticleFullMapper> fullInfoPage = repository.findLastNByRegionIdNative(regionId, language.name(), request);
        List<ArticleFullInfo> result = toFullInfoList(fullInfoPage.getContent());
        return new PageImpl<>(result, fullInfoPage.getPageable(), fullInfoPage.getTotalElements());
    }

    public List<ArticleFullInfo> toFullInfoList(List<ArticleFullMapper> fullMapperList) {
        List<ArticleFullInfo> result = new LinkedList<>();
        for (ArticleFullMapper articleFullMapper : fullMapperList) {
            ArticleFullInfo info = toFullInfo(articleFullMapper);
            result.add(info);
        }
        return result;
    }

    private static @NonNull ArticleFullInfo toFullInfo(ArticleFullMapper articleFullMapper) {
        ArticleFullInfo info = new ArticleFullInfo();
        info.setId(articleFullMapper.getId());
        info.setTitle(articleFullMapper.getTitle());
        info.setDescription(articleFullMapper.getDescription());
        info.setContent(articleFullMapper.getContent());
        info.setSharedCount(articleFullMapper.getSharedCount());
        info.setRegion(new RegionShortDTO(
                articleFullMapper.getRegionId(),
                articleFullMapper.getRegionKey(),
                articleFullMapper.getRegionName()));
        info.setCategoryJson(articleFullMapper.getCategoryJson());
        info.setSectionJson(articleFullMapper.getSectionJson());
        info.setTagJson(articleFullMapper.getTagJson());
        info.setModerator(new ProfileShortDTO(
                articleFullMapper.getModeratorId(),
                articleFullMapper.getModeratorName(),
                articleFullMapper.getModeratorSurname(),
                articleFullMapper.getModeratorPhotoId()));
        info.setViewCount(articleFullMapper.getViewCount());
        info.setLikeCount(articleFullMapper.getLikeCount());
        info.setPublishedDate(articleFullMapper.getPublishedDate());
        return info;
    }

    public ArticleFullInfo getByIdAndLang(UUID articleId) {
        Language language = LanguageUtil.currentLang();
        Optional<ArticleFullMapper> optional = repository.findByIdAndLang(articleId, language.name());
        if (optional.isEmpty()) {
            throw new ArticleNotFoundException(
                    messageSource
                            .getMessage("article.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        ArticleFullMapper mapper = optional.get();
        ArticleFullInfo info = toFullInfo(mapper);
        return info;
    }

    public Page<ArticleShortInfo> getByTagName(int size, String tagName) {
        PageRequest request = PageRequest.of(0, size, Sort.by("publishedDate").descending());
        Language language = LanguageUtil.currentLang();
        Page<ArticleShortMapper> entities = repository.findLastNByTagName(tagName.trim(), language, request);
        return new PageImpl<>(toShortInfoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    private ArticleShortInfo toShortInfo(ArticleShortMapper mapper) {
        ArticleShortInfo shortInfo = new ArticleShortInfo();
        shortInfo.setId(mapper.getId());
        shortInfo.setTitle(mapper.getTitle());
        shortInfo.setDescription(mapper.getDescription());
        shortInfo.setImage(new AttachResponseDTO(mapper.getImageId(), mapper.getImagePath()));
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


    public List<ArticleShortInfo> get4MostReadExcept(UUID articleId) {
        Language language = LanguageUtil.currentLang();
        List<ArticleShortMapper> shortMapperList = repository.find4MostReadExcept(articleId, language);
        List<ArticleShortInfo> resultList = new LinkedList<>();
        for (ArticleShortMapper mapper : shortMapperList) {
            ArticleShortInfo shortInfo = toShortInfo(mapper);
            resultList.add(shortInfo);
        }
        return resultList;
    }

    public Page<ArticleShortInfo> filterForSimpleUsers(ArticleFilterDTO filterDTO, int page, int size) {
        PaginationUtil.check(page, size);
        page--;
        Language language = LanguageUtil.currentLang();
        Page<Object[]> result = customRepository.filter(filterDTO, page, size, language);
        return new PageImpl<>(toShortInfoFromEntityList(result.getContent()), result.getPageable(), result.getTotalElements());
    }

    public Page<ArticleShortInfo> filterForModerator(ArticleFilterDTOForModerator filterDTO, int page, int size) {
        PaginationUtil.check(page, size);
        page--;
        Language language = LanguageUtil.currentLang();
        Long moderatorId = SecurityUtil.currentUserId();
        Page<Object[]> result = customRepository.filterForModerator(filterDTO, page, size, language, moderatorId);
        return new PageImpl<>(toShortInfoFromEntityList(result.getContent()), result.getPageable(), result.getTotalElements());
    }

    public Page<ArticleShortInfo> filterForPublisher(ArticleFilterDTOForPublisher filterDTO, int page, int size) {
        PaginationUtil.check(page, size);
        page--;
        Language language = LanguageUtil.currentLang();
        Page<Object[]> result = customRepository.filterForPublisher(filterDTO, page, size, language);
        return new PageImpl<>(toShortInfoFromEntityList(result.getContent()), result.getPageable(), result.getTotalElements());
    }

    private ArticleShortInfo toShortInfo(Object[] objects) {
        ArticleShortInfo shortInfo = new ArticleShortInfo();
        shortInfo.setId((UUID) objects[0]);
        shortInfo.setTitle((String) objects[1]);
        shortInfo.setDescription((String) objects[2]);
        shortInfo.setImage(new AttachResponseDTO((String) objects[3], (String) objects[4]));
        shortInfo.setPublishedDate((LocalDateTime) objects[5]);
        shortInfo.setViewCount((Long) objects[6]);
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
