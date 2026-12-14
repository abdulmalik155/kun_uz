package kunuz.uz.api.controller;

import jakarta.validation.Valid;
import kunuz.uz.api.dto.request.profile.*;
import kunuz.uz.api.dto.response.ProfileResponseDTO;
import kunuz.uz.api.mapper.profile.ProfileInfoDTO;
import kunuz.uz.api.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(value = "/api/v1/profile")
public class ProfileController {

    @Autowired
    private ProfileService service;

    @PreAuthorize(value = "hasRole('ADMIN')")
    @PostMapping(value = "")
    public ResponseEntity<ProfileResponseDTO> create(@Valid @RequestBody ProfileRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PreAuthorize(value = "hasRole('ADMIN')")
    @GetMapping(value = "/by-id")
    public ResponseEntity<ProfileResponseDTO> getById(@RequestHeader(value = "id") Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PreAuthorize(value = "hasRole('ADMIN')")
    @PutMapping(value = "")
    public ResponseEntity<ProfileResponseDTO> update(@RequestHeader(value = "profileId") Long profileId,
                                                     @Valid @RequestBody ProfileUpdateDTO dto) {
        return ResponseEntity.ok(service.updateForAdmin(profileId, dto));
    }

    @PreAuthorize(value = "hasAnyRole('USER','ADMIN','MODERATOR','PUBLISHER')")
    @PutMapping(value = "/update-any")
    public ResponseEntity<ProfileResponseDTO> updateDetail(@Valid @RequestBody ProfileUpdateDetailDTO dto) {
        return ResponseEntity.ok(service.updateDetail(dto));
    }

    @PreAuthorize(value = "hasRole('ADMIN')")
    @GetMapping(value = "/paging")
    public ResponseEntity<Page<ProfileResponseDTO>> profileList(@RequestParam(value = "page", defaultValue = "1") int page,
                                                           @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(service.paging(page, size));
    }

    @PreAuthorize(value = "hasRole('ADMIN')")
    @DeleteMapping(value = "")
    public ResponseEntity<?> deleteById(@RequestHeader(value = "profileId") Long profileId) {
        service.deleteById(profileId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PreAuthorize(value = "hasAnyRole('USER','ADMIN','MODERATOR','PUBLISHER')")
    @PutMapping(value = "/update-photo")
    public ResponseEntity<?> updatePhoto(@RequestParam(value = "fileId") String fileId){
        service.updatePhoto(fileId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize(value = "hasAnyRole('USER','ADMIN','MODERATOR','PUBLISHER')")
    @PutMapping(value = "/password")
    public ResponseEntity<Boolean> updatePassword(@RequestBody ProfilePasswordUpdateDTO dto) {
        return ResponseEntity.ok(service.updatePassword(dto));
    }


    @PreAuthorize(value = "hasRole('ADMIN')")
    @PostMapping(value = "/filter")
    public ResponseEntity<Page<ProfileInfoDTO>> filter(@RequestParam(value = "page", defaultValue = "1") int page,
                                                       @RequestParam(value = "size", defaultValue = "10") int size,
                                                       @RequestBody ProfileFilterDTO dto) {
        return ResponseEntity.ok(service.filter(page, size, dto));
    }
}
