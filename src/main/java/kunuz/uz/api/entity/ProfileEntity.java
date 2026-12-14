package kunuz.uz.api.entity;

import jakarta.persistence.*;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.enums.ProfileStatus;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

@Entity
@Table(name = "profile")
@Getter
@Setter
public class ProfileEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "profile_seq_gen")
    @SequenceGenerator(name = "profile_seq_gen",
            sequenceName = "profile_seq_db",
            allocationSize = 10
    )
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "surname", columnDefinition = "varchar(255) default 'Examplebekov'")
    private String surname = "Examplebekov";

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ProfileStatus status;

    @OneToMany(mappedBy = "profile")
    private List<ProfileRoleEntity> roleList;

    @Column(name = "visible", nullable = false, columnDefinition = "boolean default true")
    private Boolean visible = true;

    @CreationTimestamp
    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @Column(name = "deleted_date")
    private LocalDateTime deletedDate;

    @Column(name = "photo_id")
    private String photoId;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "photo_id", nullable = false, updatable = false, insertable = false)
    private AttachEntity photo;

    @Column(name = "admin_id")
    private Long adminId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", insertable = false, updatable = false, nullable = false)
    private ProfileEntity admin;

    public List<ProfileRole> getRoles() {
        List<ProfileRole> list = new LinkedList<>();
        for (ProfileRoleEntity profileRoleEntity : this.roleList) {
            list.add(profileRoleEntity.getRole());
        }
        return list;
    }
}
