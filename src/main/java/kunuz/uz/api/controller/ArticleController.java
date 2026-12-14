package kunuz.uz.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import kunuz.uz.api.dto.request.ArticleFilterDTOForModerator;
import kunuz.uz.api.dto.request.ArticleFilterDTOForPublisher;
import kunuz.uz.api.dto.request.ArticleListDTO;
import kunuz.uz.api.dto.request.ArticleRequestDTO;
import kunuz.uz.api.dto.request.profile.ArticleFilterDTO;
import kunuz.uz.api.dto.response.ArticleFullInfo;
import kunuz.uz.api.dto.response.ArticleResponseDTO;
import kunuz.uz.api.dto.response.ArticleShortInfo;
import kunuz.uz.api.enums.ArticleStatus;
import kunuz.uz.api.service.ArticleService;
import kunuz.uz.api.util.HttpRequestUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/article")
@Slf4j
public class ArticleController {

    @Autowired
    private ArticleService service;

    @PreAuthorize(value = "hasRole('MODERATOR')")
    @PostMapping(value = "/create")
    public ResponseEntity<ArticleResponseDTO> create(@RequestBody ArticleRequestDTO dto) {
        ArticleResponseDTO responseDTO = service.create(dto);
        log.info("Response dto:{} returned", responseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PreAuthorize(value = "hasRole('MODERATOR')")
    @PutMapping(value = "/update/{id}")
    public ResponseEntity<ArticleResponseDTO> update(@PathVariable(value = "id") UUID articleId,
                                                     @RequestBody ArticleRequestDTO dto) {
        return ResponseEntity.ok(service.update(articleId, dto));
    }

    @PreAuthorize(value = "hasRole('MODERATOR')")
    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") UUID id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize(value = "hasRole('PUBLISHER')")
    @PutMapping(value = "/status/{id}")
    public ResponseEntity<?> changeStatusById(@PathVariable(value = "id") UUID articleId,
                                              @RequestParam(value = "status") ArticleStatus status) {
        service.changeStatusById(articleId, status);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/by-section/{id}")
    public ResponseEntity<Page<ArticleShortInfo>> getBySectionId(@PathVariable(value = "id") Integer sectionId,
                                                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                                                 @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getBySectionId(page, size, sectionId));
    }

    @PostMapping(value = "/last-12")
    public ResponseEntity<Page<ArticleShortInfo>> getLast12Except(@RequestBody ArticleListDTO dto) {
        return ResponseEntity.ok(service.getLast12Except(dto));
    }

    @GetMapping(value = "/by-category/{id}")
    public ResponseEntity<Page<ArticleShortInfo>> getByCategoryId(@PathVariable(value = "id") Integer categoryId,
                                                                  @RequestParam(value = "page", defaultValue = "1") int page,
                                                                  @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getByCategoryId(page, size, categoryId));
    }

    @GetMapping(value = "/by-region/{id}")
    public ResponseEntity<Page<ArticleFullInfo>> findLastNByRegionId(@PathVariable(value = "id") Integer regionId,
                                                                     @RequestParam(value = "limit", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.findLastNByRegionId(size, regionId));
    }

    @GetMapping(value = "/by-id-and-lang/{id}")
    public ResponseEntity<ArticleFullInfo> getByIdAndLang(@PathVariable(value = "id") UUID articleId) {
        return ResponseEntity.ok(service.getByIdAndLang(articleId));
    }

    @GetMapping(value = "/by-tag-name")
    public ResponseEntity<Page<ArticleShortInfo>> getByTagName(@RequestParam(value = "name") String tagName,
                                                               @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ResponseEntity.ok(service.getByTagName(limit, tagName));
    }

    @GetMapping(value = "/last-4-by-section/{id}/{section-id}")
    public ResponseEntity<Page<ArticleShortInfo>> getLast4BySectionId(@PathVariable(value = "id") UUID articleId,
                                                                      @PathVariable(value = "section-id") Integer sectionId) {
        return ResponseEntity.ok(service.getLast4BySectionId(articleId, sectionId));
    }

    @PostMapping(value = "/{id}/view")
    public ResponseEntity<?> increaseArticleView(@PathVariable(value = "id") UUID articleId, HttpServletRequest request) {
        String clientIp = HttpRequestUtil.getClientIp(request);
        service.incrementViewIfUnique(articleId, clientIp);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/{id}/share")
    public ResponseEntity<?> increaseArticleShareCount(@PathVariable(value = "id") UUID articleId, HttpServletRequest request) {
        String clientIp = HttpRequestUtil.getClientIp(request);
        service.incrementShareCount(articleId, clientIp);
        return ResponseEntity.ok().build();
    }

    @GetMapping(value = "/4-most-read/{id}")
    public ResponseEntity<List<ArticleShortInfo>> get4MostReadExcept(@PathVariable(value = "id") UUID articleId) {
        return ResponseEntity.ok(service.get4MostReadExcept(articleId));
    }

    @PostMapping(value = "/public/filter")
    public ResponseEntity<Page<ArticleShortInfo>> filterForSimpleUsers(@RequestBody ArticleFilterDTO filterDTO,
                                                                       @RequestParam(value = "page", defaultValue = "1") int page,
                                                                       @RequestParam(value = "size", defaultValue = "10") int size) {
        Page<ArticleShortInfo> shortInfoPage = service.filterForSimpleUsers(filterDTO, page, size);
        if (shortInfoPage.getContent().isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(shortInfoPage);
    }

    @PreAuthorize(value = "hasRole('MODERATOR')")
    @PostMapping(value = "/filter/moderator")
    public ResponseEntity<Page<ArticleShortInfo>> filterForModerator(@RequestBody ArticleFilterDTOForModerator filterDTO,
                                                                     @RequestParam(value = "page", defaultValue = "1") int page,
                                                                     @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.filterForModerator(filterDTO, page, size));
    }

    @PreAuthorize(value = "hasRole('PUBLISHER')")
    @PostMapping(value = "/filter/publisher")
    public ResponseEntity<Page<ArticleShortInfo>> filterForPublisher(@RequestBody ArticleFilterDTOForPublisher filterDTO,
                                                                     @RequestParam(value = "page", defaultValue = "1") int page,
                                                                     @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.filterForPublisher(filterDTO, page, size));
    }
}
