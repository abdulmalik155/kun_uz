package kunuz.uz.api.entity;

import jakarta.persistence.*;
import kunuz.uz.api.dto.response.AttachResponseDTO;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "attach")
@Getter
@Setter
public class AttachEntity {
    @Id
    private String id;

    @Column(name = "original_name", nullable = false, columnDefinition = "text")
    private String originalName;

    @Column(name = "path", nullable = false, columnDefinition = "text")
    private String path;

    @Column(name = "size", nullable = false)
    private Long size;

    @Column(name = "extension", nullable = false)
    private String extension;

    @Column(name = "creator_id", nullable = false)
    private Long creatorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", insertable = false, updatable = false, nullable = false)
    private ProfileEntity creator;


    @CreationTimestamp
    @Column(name = "created_date",nullable = false, updatable = false)
    private LocalDateTime createdDate;



    public AttachResponseDTO toResponseDTO(){
        AttachResponseDTO dto = new AttachResponseDTO(this.id, this.path);
        return dto;
    }
}
