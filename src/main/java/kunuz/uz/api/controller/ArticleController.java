package kunuz.uz.api.controller;

import jakarta.servlet.http.HttpServletRequest;
import kunuz.uz.api.dto.request.ArticleFilterDTOForModerator;
import kunuz.uz.api.dto.request.ArticleListDTO;
import kunuz.uz.api.dto.request.ArticleRequestDTO;
import kunuz.uz.api.dto.request.profile.ArticleFilterDTO;
import kunuz.uz.api.dto.response.ArticleFullInfo;
import kunuz.uz.api.dto.response.ArticleResponseDTO;
import kunuz.uz.api.dto.response.ArticleShortInfo;
import kunuz.uz.api.enums.ArticleStatus;
import kunuz.uz.api.service.ArticleService;
import kunuz.uz.api.util.HttpRequestUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/v1/article")
public class ArticleController {

    @Autowired
    private ArticleService service;

    @PostMapping(value = "")
    public ResponseEntity<ArticleResponseDTO> create(@RequestBody ArticleRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping(value = "")
    public ResponseEntity<ArticleResponseDTO> update(@RequestHeader("article-id") UUID articleId,
                                                     @RequestBody ArticleRequestDTO dto) {
        return ResponseEntity.ok(service.update(articleId, dto));
    }

    @DeleteMapping(value = "")
    public ResponseEntity<?> delete(@RequestHeader("id") UUID id) {
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(service.delete(id));
    }

    @PutMapping(value = "/status")
    public ResponseEntity<?> changeStatusById(@RequestHeader("article-id") UUID articleId,
                                              @RequestParam("status") ArticleStatus status) {
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(service.changeStatusById(articleId, status));
    }

    @GetMapping(value = "/by-section")
    public ResponseEntity<Page<ArticleShortInfo>> getBySectionId(@RequestHeader(value = "section-id") Integer sectionId,
                                                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                                                 @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getBySectionId(page, size, sectionId));
    }

    @PostMapping(value = "/last-12")
    public ResponseEntity<Page<ArticleShortInfo>> getLast12Except(@RequestBody ArticleListDTO dto) {
        return ResponseEntity.ok(service.getLast12Except(dto));
    }

    @GetMapping(value = "/by-category")
    public ResponseEntity<Page<ArticleShortInfo>> getByCategoryId(@RequestHeader(value = "category-id") Integer categoryId,
                                                                  @RequestParam(value = "page", defaultValue = "1") int page,
                                                                  @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getByCategoryId(page, size, categoryId));
    }

    @GetMapping(value = "/by-region")
    public ResponseEntity<Page<ArticleFullInfo>> findLastNByRegionId(@RequestHeader(value = "region-id") Integer regionId,
                                                               @RequestParam(value = "limit", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.findLastNByRegionId(size, regionId));
    }

    @GetMapping(value = "/by-id-and-lang")
    public ResponseEntity<ArticleFullInfo> getByIdAndLang(@RequestHeader(value = "article-id") UUID articleId) {
        return ResponseEntity.ok(service.getByIdAndLang(articleId));
    }

    @GetMapping(value = "/by-tag-name")
    public ResponseEntity<Page<ArticleShortInfo>> getByTagName(@RequestHeader(value = "tag-name") String tagName,
                                                               @RequestParam(value = "page", defaultValue = "1") int page,
                                                               @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getByTagName(page, size, tagName));
    }

    @GetMapping(value = "/last-4-by-section")
    public ResponseEntity<Page<ArticleShortInfo>> getLast4BySectionId(@RequestHeader("article-id") UUID articleId,
                                                                      @RequestHeader(value = "section-id") Integer sectionId) {
        return ResponseEntity.ok(service.getLast4BySectionId(articleId, sectionId));
    }

    @PostMapping(value = "/{id}/view")
    public ResponseEntity<?> increaseArticleView(@PathVariable("id") UUID articleId, HttpServletRequest request){
        String clientIp = HttpRequestUtil.getClientIp(request);
        service.incrementViewIfUnique(articleId, clientIp);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/{id}/share")
    public ResponseEntity<?> increaseArticleShareCount(@PathVariable("id") UUID articleId, HttpServletRequest request){
        String clientIp = HttpRequestUtil.getClientIp(request);
        service.incrementShareCount(articleId, clientIp);
        return ResponseEntity.ok().build();
    }

    @GetMapping(value = "/4-most-read/{id}")
    public ResponseEntity<List<ArticleShortInfo>> get4MostReadExcept(@PathVariable("id") UUID articleId) {
        return ResponseEntity.ok(service.get4MostReadExcept(articleId));
    }

    @PostMapping(value = "/public/filter")
    public ResponseEntity<Page<ArticleShortInfo>> filterForSimpleUsers(@RequestBody ArticleFilterDTO filterDTO,
                                                                       @RequestParam(value = "page", defaultValue = "1") int page,
                                                                       @RequestParam(value = "size", defaultValue = "10") int size){
        return ResponseEntity.ok(service.filterForSimpleUsers(filterDTO, page,size));
    }

    @PostMapping(value = "/public/filter/moderator")
    public ResponseEntity<Page<ArticleShortInfo>> filterForModerator(@RequestBody ArticleFilterDTOForModerator filterDTO,
                                                                       @RequestParam(value = "page", defaultValue = "1") int page,
                                                                       @RequestParam(value = "size", defaultValue = "10") int size){
        return ResponseEntity.ok(service.filterForModerator(filterDTO, page,size));
    }

    //    15. Filter Article (title,region_id,category_id,published_date_from,published_date_to) with Pagination (PUBLISHER)
    //        (Bu API oddiy foydalanuvchilar uchun search/qidirish uchun ishlatiladi. Berilgan parameter-lari orqali search qilish mumkun. Bu api faqat PUBLISH bo'lgan maqolalarni retunr qiladi xalos.)
    //        ArticleShortInfo
    //    16. Filter Article for Moderators
    //       (title,region_id,category_id,crated_date_from,created_date_to
    //        published_date_from,published_date_to,status) with Pagination (MODERATOR)
    //       (Bu API faqat moderator uchun ishlaydi. Bu API faqat moderatorning maqolalarini return qiladi. Sear qilsa ham o'zining maqolalari orasidan search qiladi. Maqolaning statusi hohlagan bo'lishi mumkun.)
    //       ArticleShortInfo
    //    17. Filter Article for Moderators
    //         (title,region_id,category_id,crated_date_from,created_date_to
    //          published_date_from,published_date_to,moderator_id,publisher_id,status) with Pagination (PUBLISHER)
    //          (Bu API larcha Publisher-lar tamonidan ishlatiladi. Maqolaning statu-si har qadnay bo'lishi mumkun.)
    //          ArticleShortInfo
    //
    //    ArticleShortInfo
    //         id(uuid),title,description,image(id,url),published_date
    //    ArticleFullInfo
    //    id(uuid),title,description,content,shared_count,
    //        region(key,name),categoryList[{key,name},{}], sectionList[{id,name},{id,name}] published_date,view_count,like_count,
    //        tagList[name,name]
}
