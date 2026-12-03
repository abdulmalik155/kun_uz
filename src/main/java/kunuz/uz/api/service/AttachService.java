package kunuz.uz.api.service;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import kunuz.uz.api.dto.response.AttachResponseDTO;
import kunuz.uz.api.entity.AttachEntity;
import kunuz.uz.api.exceptions.AttachFileNotFoundException;
import kunuz.uz.api.exceptions.EmptyFileException;
import kunuz.uz.api.repository.interfaces.AttachRepository;
import kunuz.uz.api.util.PaginationUtil;
import kunuz.uz.api.util.SecurityUtil;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class AttachService {

    @Autowired
    private AttachRepository repository;

    @Value("${attach.folder.name}")
    private String folderName;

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
            if(!folder.exists()){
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
            return toDTO(entity);
        }catch (IOException ex){
            ex.printStackTrace();
            throw new RuntimeException();
        }
    }

    private AttachResponseDTO toDTO(AttachEntity entity) {
        AttachResponseDTO dto = new AttachResponseDTO(entity.getId(), entity.getPath());
        return dto;
    }

    private String getExtension(@Nullable String originalFilename) {
        int lastDot = originalFilename.lastIndexOf(".");
        return originalFilename.substring(lastDot);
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
            if (e instanceof AttachFileNotFoundException ex){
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
            e.printStackTrace();
            throw new RuntimeException("Could not read the file!");
        }
    }

    @Transactional(rollbackOn = {Exception.class, RuntimeException.class})
    public boolean delete(String id) {
        AttachEntity entity = getOrThrow(id);
        repository.delete(entity);
        File file = new File(getPath(entity));
        boolean isDeleted = false;
        if (file.exists()) {
            isDeleted = file.delete();
        }
        if (!isDeleted){
            throw new RuntimeException("Something went wrong");
        }
        return isDeleted;
    }

    public PageImpl<AttachResponseDTO> getAll(int page, int size) {
        PaginationUtil.check(page,size);
        page--;
        Pageable pageable = PageRequest.of(page, size);
        Page<AttachEntity> entityPages = repository.findAll(pageable);
        return new PageImpl<>(entityPages.stream().map(this::toDTO).toList(), pageable, entityPages.getTotalElements());
    }

    private String getPath(AttachEntity entity) {
        return folderName + "/" + entity.getPath() + "/" + entity.getId();
    }

    private AttachEntity getOrThrow(String fileId) {
        return repository.findById(fileId).orElseThrow(()->
                new AttachFileNotFoundException("File not found"));
    }
}
