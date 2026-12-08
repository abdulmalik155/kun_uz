package kunuz.uz.api.service;

import jakarta.transaction.Transactional;
import kunuz.uz.api.dto.response.AttachResponseDTO;
import kunuz.uz.api.entity.AttachEntity;
import kunuz.uz.api.exceptions.AttachFileNotFoundException;
import kunuz.uz.api.exceptions.EmptyFileException;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.repository.interfaces.AttachRepository;
import kunuz.uz.api.util.PaginationUtil;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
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

    @Transactional(rollbackOn = {RuntimeException.class})
    public AttachResponseDTO upload(MultipartFile file, Long creatorId) {
        if (file.isEmpty()) {
            throw new EmptyFileException("Given file is empty or not found");
        }

        try {
            String pathFolder = getYMDString();
            String key = UUID.randomUUID().toString();
            String extension = getExtension(file.getOriginalFilename());

            File folder = new File(folderName + "/" + pathFolder);
            if (!folder.exists()) {
                boolean created = folder.mkdirs();
            }

            byte[] bytesOfFile = file.getBytes();
            Path path = Paths.get(folderName + "/" + pathFolder + "/" + key + "." + extension);

            Files.write(path, bytesOfFile);

            AttachEntity entity = new AttachEntity();
            entity.setId(key + "." + extension);
            entity.setPath(pathFolder);
            entity.setSize(file.getSize());
            entity.setOriginalName(file.getOriginalFilename());
            entity.setCreatorId(creatorId);
            entity.setExtension(extension);
            repository.save(entity);
            AttachResponseDTO dto = toDTO(entity);
            log.info("attach media is created with id:{}", dto.id());
            return dto;
        } catch (IOException ex) {
            ex.printStackTrace();
            throw new RuntimeException();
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
                throw new AttachFileNotFoundException("File not found: " + fileId);
            }
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream"; // Fallback content type
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
            if (e instanceof AttachFileNotFoundException ex) {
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

            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + entity.getOriginalName() + "\"").body(resource);
            } else {
                throw new RuntimeException("Could not read the file!");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Could not read the file!", e);
        }
    }

    @Transactional(rollbackOn = {Exception.class, RuntimeException.class})
    public void delete(String id, Long creatorId) {
        AttachEntity entity = getOrThrow(id);
        if(!entity.getCreatorId().equals(creatorId)){
            throw new RuntimeException(String.format("Profile with id:%s isn't the owner of the media with id: %s", creatorId, id));
        }
        repository.delete(entity);
        File file = new File(getPath(entity));
        boolean isDeleted = false;
        if (file.exists()) {
            isDeleted = file.delete();
        }
        if (!isDeleted) {
            throw new RuntimeException(String.format("Media with id:%s isn't deleted, profile id:%s",id, creatorId));
        }
        log.info("Attach media with id:{} is deleted by profile id:{}", id, creatorId);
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

    private AttachEntity getOrThrow(String fileId) {
        return repository.findById(fileId).orElseThrow(() ->
                new AttachFileNotFoundException("File not found"));
    }
}
