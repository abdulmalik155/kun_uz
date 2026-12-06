package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.profile.*;
import kunuz.uz.api.dto.response.ProfileResponseDTO;
import kunuz.uz.api.dto.response.ProfileShortDTO;
import kunuz.uz.api.entity.ProfileEntity;
import kunuz.uz.api.entity.ProfileRoleEntity;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.enums.ProfileStatus;
import kunuz.uz.api.exceptions.AppBadException;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.exceptions.profile.PasswordMismatchException;
import kunuz.uz.api.exceptions.profile.ProfileExistsException;
import kunuz.uz.api.exceptions.profile.ProfileNotFoundException;
import kunuz.uz.api.mapper.profile.ProfileInfoDTO;
import kunuz.uz.api.mapper.profile.ProfileShort;
import kunuz.uz.api.repository.custom.classes.ProfileCustomRepository;
import kunuz.uz.api.repository.interfaces.ProfileRepository;
import kunuz.uz.api.util.PaginationUtil;
import kunuz.uz.api.util.ProfileUtil;
import kunuz.uz.api.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Service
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

    @Transactional(rollbackFor = {RuntimeException.class})
    public ProfileResponseDTO create(ProfileRequestDTO dto) {
        createCheck(dto);
        ProfileEntity entity = new ProfileEntity();
        entity.setName(dto.getName());
        entity.setSurname(dto.getSurname());
        entity.setUsername(dto.getUsername());
        entity.setVisible(true);
        entity.setStatus(ProfileStatus.ACTIVE);
        entity.setPassword(encoder.encode(dto.getPassword()));
        entity.setAdminId(SecurityUtil.currentUserId());
        repository.save(entity);
        roleService.create(entity.getId(), dto.getRoleList());
        ProfileResponseDTO responseDTO = util.toDto(entity);
        responseDTO.setRoleList(roleService.getAllByProfileId(entity.getId()));
        return responseDTO;
    }

    private void createCheck(ProfileRequestDTO dto) {
        Optional<ProfileEntity> optionalExisting = repository.findByUsernameAndVisibleTrue(dto.getUsername().trim());
        if (optionalExisting.isPresent()) {
            throw new ProfileExistsException("Profile already exists");
        }
        dto.getRoleList()
                .removeIf(profileRole ->
                        profileRole.equals(ProfileRole.ROLE_USER) || profileRole.equals(ProfileRole.ROLE_ADMIN));
        if (dto.getRoleList().isEmpty()) {
            throw new IllegalArgumentException("Admin can not create another admin or user");
        }
    }

    @Transactional(rollbackFor = {RuntimeException.class})
    public ProfileResponseDTO updateForAdmin(Long profileId, ProfileUpdateDTO newDto) {
        Optional<ProfileEntity> optionalExisting = repository.findByUsernameAndVisibleTrue(newDto.getUsername().trim());
        if (optionalExisting.isEmpty()) {
            throw new ProfileNotFoundException("Profile doesn't exists");
        }
        ProfileEntity entity = optionalExisting.get();
        if (!entity.getAdminId().equals(SecurityUtil.currentUserId()))
            throw new UnauthorizedProfileException("Every admin can only access profile he's attached to");
        entity.setName(newDto.getName());
        entity.setSurname(newDto.getSurname());
        entity.setUsername(newDto.getUsername());
        repository.save(entity);
        roleService.merge(profileId, newDto.getRoleList());
        ProfileResponseDTO responseDTO = util.toDto(entity);
        responseDTO.setRoleList(newDto.getRoleList());
        return responseDTO;
    }

    public ProfileResponseDTO updateDetail(ProfileUpdateDetailDTO dto) {
        ProfileEntity entityToUpdate = getOrThrow(SecurityUtil.currentUserId());
        entityToUpdate.setName(dto.getName());
        entityToUpdate.setSurname(dto.getSurname());
        entityToUpdate.setPhotoId(dto.getPhotoId());
        repository.save(entityToUpdate);
        return util.toDto(entityToUpdate);
    }

    private ProfileEntity getOrThrow(Long id) {
        return repository.findByIdAndVisibleTrue(id)
                .orElseThrow(() -> new ProfileNotFoundException(String.format("There is no profile with such id %s", id)));
    }

    public Page<ProfileResponseDTO> paging(int page, int size) {
        PaginationUtil.check(page, size);
        page--;
        PageRequest request = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<ProfileEntity> entities = repository.findAllWithRole(SecurityUtil.currentUserId(), request);
        return new PageImpl<>(util.toDtoList(entities.getContent()), entities.getPageable(), entities.getTotalElements());
    }

    public void deleteById(Long profileId) {
        ProfileEntity existing = getOrThrow(profileId);
        if (!existing.getAdminId().equals(SecurityUtil.currentUserId()))
            throw new UnauthorizedProfileException("Unauthorized to change this profile");
        repository.updateVisibleById(profileId);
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

    public ProfileResponseDTO getById(Long id) {
        ProfileResponseDTO dto = util.toDto(getOrThrow(id));
        dto.setRoleList(roleService.getAllByProfileId(id));
        return dto;
    }

    public ProfileShortDTO getByIdShort(Long id, ProfileRole role) {
        Optional<ProfileShort> optional = repository.findByIdShort(id, role);
        if (optional.isEmpty()) {
            throw new AppBadException("Moderator not found");
        }
        ProfileShort profileShort = optional.get();
        ProfileShortDTO dto = new ProfileShortDTO(profileShort.getId(), profileShort.getName(), profileShort.getSurname(), profileShort.getPhotoId());
        return dto;
    }

    public Boolean updatePassword(ProfilePasswordUpdateDTO dto) {
        ProfileEntity entity = getOrThrow(SecurityUtil.currentUserId());
        if (!encoder.matches(dto.getCurrentPassword(), entity.getPassword())) {
            throw new PasswordMismatchException("Wrong password");
        }
        entity.setPassword(encoder.encode(dto.getNewPassword().trim()));
        repository.save(entity);
        return true;
    }
}
