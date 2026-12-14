package kunuz.uz.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.CurrentTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "region")
@Getter
@Setter

public class RegionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "order_number", nullable = false, unique = true)
    private Integer orderNumber;

    @Column(name = "name_uz", nullable = false, unique = true,columnDefinition = "varchar(255) default 'Viloyat'")
    private String nameUz;

    @Column(name = "name_ru", nullable = false, unique = true, columnDefinition = "varchar(255) default 'Регион'")
    private String nameRu;

    @Column(name = "name_en", nullable = false, unique = true, columnDefinition = "varchar(255) default 'Region'")
    private String nameEn;

    @Column(name = "visible", nullable = false, columnDefinition = "boolean default true")
    private Boolean visible = Boolean.TRUE;

    @Column(name = "key", unique = true, nullable = false, columnDefinition = "varchar(255) default 'region'")
    private String key;

    @Column(name = "admin_id", nullable = false)
    private Long adminId;

    @ManyToOne
    @JoinColumn(name = "admin_id", insertable = false, updatable = false, nullable = false)
    private ProfileEntity admin;

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @Column(name = "deleted_date")
    private LocalDateTime deletedDate;

    @CreationTimestamp
    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;
}

