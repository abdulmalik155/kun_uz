package kunuz.uz.api.controller;

import kunuz.uz.api.dto.response.AttachResponseDTO;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.service.AttachService;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/attach")
public class AttachController {
//    4. Pagination (ADMIN)
//    5. Delete by id (delete from system and table) (ADMIN)
    @Autowired
    private AttachService service;

    @PreAuthorize(value = "hasAnyRole('USER','ADMIN','MODERATOR','PUBLISHER')")
    @PostMapping("/upload")
    public ResponseEntity<AttachResponseDTO> upload(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(service.upload(file));
    }

    @GetMapping("/open/{fileId}")
    public ResponseEntity<?> open(@PathVariable("fileId") String fileId) {
        return service.open(fileId);
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> download(@PathVariable("fileId") String fileId) {
        return service.download(fileId);
    }

    @PreAuthorize(value = "hasRole('ADMIN')")
    @DeleteMapping("/delete/{fileId}")
    public ResponseEntity<Boolean> delete(@PathVariable("fileId") String fileId) {
        service.delete(fileId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize(value = "hasRole('ADMIN')")
    @GetMapping("/paging")
    public ResponseEntity<Page<AttachResponseDTO>> paging(@RequestParam(value = "page", defaultValue = "1") int page,
                                                          @RequestParam(value = "size", defaultValue = "10") int size) {
        Page<AttachResponseDTO> result = service.getAll(page, size);
        if (result.getContent().isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(result);
    }

}
