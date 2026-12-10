package kunuz.uz.api.service;

import kunuz.uz.api.dto.response.AttachResponseDTO;
import kunuz.uz.api.entity.AttachEntity;
import kunuz.uz.api.exceptions.AccessForbiddenException;
import kunuz.uz.api.exceptions.AttachFileNotFoundException;
import kunuz.uz.api.exceptions.EmptyFileException;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.repository.interfaces.AttachRepository;
import kunuz.uz.api.util.LanguageUtil;
import kunuz.uz.api.util.PaginationUtil;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class AttachService {

    @Autowired
    private AttachRepository repository;

    @Value("${attach.folder.name}")
    private String folderName;

    @Value("${server.port}")
    private String port;

    @Autowired
    private MessageSource messageSource;

    @Transactional(rollbackFor = {Exception.class})
    public AttachResponseDTO upload(MultipartFile file) {
        Long creatorId = SecurityUtil.currentUserId();

        if (file.isEmpty()) {
            log.warn("In upload() method of Attach API incoming multipart file is empty:{}", file);
            throw new EmptyFileException(
                    messageSource
                            .getMessage("attach.empty.file", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }

        try {
            String pathFolder = getYMDString();
            String key = UUID.randomUUID().toString();
            String extension = getExtension(file.getOriginalFilename());

            Path path = Paths.get(folderName + "/" + pathFolder + "/" + key + "." + extension);
            Files.createDirectories(path.getParent());

            try (InputStream fileInputStream = file.getInputStream()) {
                Files.copy(fileInputStream, path);
            }

            AttachEntity entity = new AttachEntity();
            entity.setId(key + "." + extension);
            entity.setPath(pathFolder);
            entity.setSize(file.getSize());
            entity.setOriginalName(file.getOriginalFilename());
            entity.setCreatorId(creatorId);
            entity.setExtension(extension);
            try {
                repository.save(entity);
            } catch (RuntimeException dbEx) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ex) {
                    log.warn("Failed to delete orphaned file at path = {} after DB save failed", path, ex);
                }
                log.error("Failed to save the file to DB ", dbEx);
                throw new RuntimeException(
                        messageSource
                                .getMessage("attach.upload.failed",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
                );
            }
            AttachResponseDTO dto = toDTO(entity);
            log.info("Attach media is created with id:{}", dto.id());
            return dto;
        } catch (IOException ex) {
            log.error("IOException was thrown with cause:", ex);
            throw new RuntimeException(
                    messageSource
                            .getMessage("attach.upload.failed",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
    }

    private AttachResponseDTO toDTO(AttachEntity entity) {
        AttachResponseDTO dto = new AttachResponseDTO(entity.getId(), openUrl(entity.getId()));
        return dto;
    }

    public String openUrl(String fileId) {
        return "http://localhost:" + port + "/api/v1/attach/open/" + fileId;
    }

    private String getExtension(@Nullable String originalFilename) {
        int lastDot = originalFilename.lastIndexOf(".");
        return originalFilename.substring(lastDot + 1);
    }

    private String getYMDString() {
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();
        int dayOfMonth = now.getDayOfMonth();
        return year + "/" + month + "/" + dayOfMonth;
    }

    public ResponseEntity<Resource> open(String fileId) {
        AttachEntity entity = getOrThrow(fileId);
        Path filePath = Paths.get(getPath(entity)).normalize();
        Resource resource = null;
        try {
            resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                throw new AttachFileNotFoundException(
                        messageSource
                                .getMessage("attach.file.not.found",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
                );
            }
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream"; // Fallback content type
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (Exception e) {
            log.error("Exception or it's subclass was thrown due to:", e);
            if (e instanceof AttachFileNotFoundException ex) {
                log.warn("File doesn't exist with fileId:{}", fileId, ex);
                throw ex;
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    public ResponseEntity<Resource> download(String id) {
        try {
            AttachEntity entity = getOrThrow(id);
            Path filePath = Paths.get(getPath(entity)).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + entity.getOriginalName() + "\"").body(resource);
            } else {
                log.warn("Resource doesn't exist or is not readable, resource:{}, file path:{}, file id{}", resource, filePath, id);
                throw new RuntimeException(
                        messageSource
                                .getMessage("attach.file.read.failed",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
                );
            }
        } catch (MalformedURLException e) {
            log.error("Invalid url, file id:{}. MalformedURLException due to:", id, e);
            throw new RuntimeException(
                    messageSource
                            .getMessage("attach.file.read.failed",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
    }

    @Transactional(rollbackFor = {Exception.class})
    public void delete(String id) {
        Long creatorId = SecurityUtil.currentUserId();
        AttachEntity entity = getOrThrow(id);
        if (!entity.getCreatorId().equals(creatorId)) {
            log.warn("Profile with id:{} isn't the owner of the media with id: {}", creatorId, id);
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("attach.forbidden.profile",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
        repository.delete(entity);
        try {
            Files.delete(Paths.get(getPath(entity)));
        } catch (IOException e) {
            log.error("Media with id:{} isn't deleted, profile with id:{}", id, creatorId, e);
            throw new RuntimeException(
                    messageSource
                            .getMessage("attach.file.delete.failed",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
        log.info("Attach media with id:{} is deleted by profile with id:{}", id, creatorId);
    }

    private AttachEntity getOrThrow(String fileId) {
        Optional<AttachEntity> optional = repository.findById(fileId);
        if (optional.isEmpty()) {
            log.warn("File with id:{} was not found", fileId);
            throw new AttachFileNotFoundException(
                    messageSource
                            .getMessage("attach.file.not.found",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
        return optional.get();
    }

    public PageImpl<AttachResponseDTO> getAll(int page, int size) {
        PaginationUtil.check(page, size);
        page--;
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<AttachEntity> entityPages = repository.findAll(pageable);
        return new PageImpl<>(entityPages.stream().map(this::toDTO).toList(), pageable, entityPages.getTotalElements());
    }

    private String getPath(AttachEntity entity) {
        return folderName + "/" + entity.getPath() + "/" + entity.getId();
    }
}
