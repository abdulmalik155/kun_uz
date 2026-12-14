package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.profile.*;
import kunuz.uz.api.dto.response.ProfileResponseDTO;
import kunuz.uz.api.entity.AttachEntity;
import kunuz.uz.api.entity.ProfileEntity;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.enums.ProfileStatus;
import kunuz.uz.api.exceptions.AccessForbiddenException;
import kunuz.uz.api.exceptions.profile.PasswordMismatchException;
import kunuz.uz.api.exceptions.profile.ProfileExistsException;
import kunuz.uz.api.exceptions.profile.ProfileNotFoundException;
import kunuz.uz.api.mapper.profile.ProfileInfoDTO;
import kunuz.uz.api.repository.custom.classes.ProfileCustomRepository;
import kunuz.uz.api.repository.interfaces.ProfileRepository;
import kunuz.uz.api.util.LanguageUtil;
import kunuz.uz.api.util.PaginationUtil;
import kunuz.uz.api.util.ProfileUtil;
import kunuz.uz.api.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class ProfileService {

    @Autowired
    private ProfileRepository repository;

    @Autowired
    private ProfileCustomRepository customRepository;

    @Autowired
    private ProfileUtil util;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private ProfileRoleService roleService;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private AttachService attachService;

    @Transactional
    public ProfileResponseDTO create(ProfileRequestDTO dto) {
        createCheck(dto);
        Long adminId = SecurityUtil.currentUserId();
        ProfileEntity entity = new ProfileEntity();
        entity.setName(dto.getName());
        entity.setSurname(dto.getSurname());
        entity.setUsername(dto.getUsername());
        entity.setVisible(true);
        entity.setStatus(ProfileStatus.ACTIVE);
        entity.setPassword(encoder.encode(dto.getPassword()));
        entity.setAdminId(adminId);
        repository.save(entity);
        log.debug("Profile with id:{} was saved by admin with id:{}", entity.getId(), adminId);
        roleService.create(entity.getId(), dto.getRoleList());
        log.debug("Profile with id:{} was merged with profileRoles:{} by admin with id:{}", entity.getId(), dto.getRoleList(), adminId);
        ProfileResponseDTO responseDTO = util.toDto(entity);
        responseDTO.setRoleList(dto.getRoleList());
        log.info("Profile with id:{} was created by admin with id:{}", entity.getId(), adminId);
        return responseDTO;
    }

    private void createCheck(ProfileRequestDTO dto) {
        Optional<ProfileEntity> optional = repository.findByUsernameAndVisibleTrue(dto.getUsername().trim());
        if (optional.isPresent()) {
            log.warn("Profile with username:{} already exists", optional.get().getUsername());
            throw new ProfileExistsException(
                    messageSource
                            .getMessage("profile.already.exists", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        if (dto.getRoleList().contains(ProfileRole.ROLE_USER) || dto.getRoleList().contains(ProfileRole.ROLE_ADMIN)) {
            log.warn("Admin with id:{} is trying to create another admin or user", SecurityUtil.currentUserId());
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("profile.cannot.create.admin.or.user", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        if (dto.getRoleList().isEmpty()) {
            log.warn("Admin with id:{} is trying to create a profile with no roles", SecurityUtil.currentUserId());
            throw new IllegalArgumentException(
                    messageSource
                            .getMessage("profile.roles.empty", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
    }

    @Transactional
    public ProfileResponseDTO updateForAdmin(Long profileId, ProfileUpdateDTO newDto) {
        Long adminId = SecurityUtil.currentUserId();
        Optional<ProfileEntity> optionalExisting = repository.findByUsernameAndVisibleTrue(newDto.getUsername().trim());
        if (optionalExisting.isEmpty()) {
            log.warn("Admin with id:{} is trying to update non-existent profile with id:{}", adminId, profileId);
            throw new ProfileNotFoundException(
                    messageSource
                            .getMessage("profile.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        ProfileEntity entity = optionalExisting.get();
        if (entity.getAdminId() != null && !entity.getAdminId().equals(adminId)) {
            log.warn("Admin with id:{} is not the creator of profile with id:{}", adminId, profileId);
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("profile.forbidden.not.attached", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        entity.setName(newDto.getName());
        entity.setSurname(newDto.getSurname());
        entity.setUsername(newDto.getUsername());
        entity.setUpdatedDate(LocalDateTime.now());
        if (entity.getAdminId() == null) {
            entity.setAdminId(adminId);
        }
        repository.save(entity);
        log.debug("Admin with id:{} saved to DB updated info of profile with id:{}", adminId, profileId);
        roleService.merge(profileId, newDto.getRoleList());
        log.debug("Admin with id:{} updated roleList of profile with id:{} to:{}", adminId, profileId, newDto.getRoleList());
        ProfileResponseDTO responseDTO = util.toDto(entity);
        responseDTO.setRoleList(newDto.getRoleList());
        log.info("Profile with id:{} was updated by admin with id:{}", profileId, adminId);
        return responseDTO;
    }

    @Transactional
    public ProfileResponseDTO updateDetail(ProfileUpdateDetailDTO dto) {
        Long profileId = SecurityUtil.currentUserId();
        ProfileEntity entityToUpdate = getOrThrow(profileId);
        entityToUpdate.setName(dto.getName());
        entityToUpdate.setSurname(dto.getSurname());
        entityToUpdate.setPhotoId(dto.getPhotoId());
        entityToUpdate.setUpdatedDate(LocalDateTime.now());
        repository.save(entityToUpdate);
        log.info("Profile with id:{} updated it's own details permitted to update", profileId);
        return util.toDto(entityToUpdate);
    }

    private ProfileEntity getOrThrow(Long id) {
        Optional<ProfileEntity> optional = repository.findByIdAndVisibleTrue(id);
        if (optional.isEmpty()) {
            log.warn("Profile with id:{} not found", id);
            throw new ProfileNotFoundException(
                    messageSource
                            .getMessage("profile.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        return optional.get();
    }

    @Transactional
    public void deleteById(Long profileId) {
        Long adminId = SecurityUtil.currentUserId();
        ProfileEntity existing = getOrThrow(profileId);
        if (!existing.getAdminId().equals(adminId)) {
            log.warn("Admin with id:{} is not the creator of profile with id:{}", adminId, profileId);
            throw new AccessForbiddenException(
                    messageSource
                            .getMessage("profile.forbidden.change", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        repository.updateVisibleById(profileId, LocalDateTime.now());
        log.info("Profile with id:{} was soft deleted(visible=false) by admin with id:{}", profileId, adminId);
    }

    @Transactional
    public Boolean updatePassword(ProfilePasswordUpdateDTO dto) {
        ProfileEntity entity = getOrThrow(SecurityUtil.currentUserId());
        if (!encoder.matches(dto.getCurrentPassword(), entity.getPassword())) {
            log.warn("Current password didn't match with input of profile with id:{}", entity.getId());
            throw new PasswordMismatchException(
                    messageSource
                            .getMessage("profile.wrong.password", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        entity.setPassword(encoder.encode(dto.getNewPassword().trim()));
        repository.save(entity);
        log.info("Profile with id:{} successfully updated its password", entity.getId());
        return true;
    }

    public ProfileResponseDTO getById(Long id) {
        ProfileResponseDTO dto = util.toDto(getOrThrow(id));
        dto.setRoleList(roleService.getAllByProfileId(id));
        return dto;
    }

    public Page<ProfileResponseDTO> paging(int page, int size) {
        Long adminId = SecurityUtil.currentUserId();
        page = PaginationUtil.check(page, size);
        PageRequest request = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<ProfileEntity> entities = repository.findAll(adminId, request);
        return new PageImpl<>(util.toDtoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    public Page<ProfileInfoDTO> filter(int page, int size, ProfileFilterDTO dto) {
        PaginationUtil.check(page, size);
        page--;
        Page<Object[]> entities = customRepository.filter(page, size, dto);
        return new PageImpl<>(toInfoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    private List<ProfileInfoDTO> toInfoList(List<Object[]> iterable) {
        List<ProfileInfoDTO> list = new LinkedList<>();
        for (Object[] object : iterable) {
            ProfileInfoDTO dto = new ProfileInfoDTO();
            dto.setId((Long) object[0]);
            dto.setName((String) object[1]);
            dto.setSurname((String) object[2]);
            dto.setUsername((String) object[3]);
            dto.setRoleList(Arrays.stream(((Object[]) object[4])).map(role -> (ProfileRole) role).toList());
            dto.setCreatedDate((LocalDateTime) object[5]);
            dto.setStatus((ProfileStatus) object[6]);
            if (object[7] != null) {
                dto.setPhotoId((Long) object[7]);
            }
            list.add(dto);
        }
        return list;
    }

    @Transactional
    public void updatePhoto(String fileId) {
        Long currentUserId = SecurityUtil.currentUserId();
        ProfileEntity entity = getOrThrow(currentUserId);
        String profileCurrentPhotoId = entity.getPhotoId();
        if(profileCurrentPhotoId != null && profileCurrentPhotoId.equals(fileId)){
            return;
        }
        AttachEntity attachEntity = attachService.getOrThrow(fileId);
        repository.updatePhotoById(entity.getId(), attachEntity.getId(), LocalDateTime.now());
        if(profileCurrentPhotoId == null ){
            return;
        }
        attachService.delete(profileCurrentPhotoId);
    }
}
