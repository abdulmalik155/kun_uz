package kunuz.uz.api.service;


import io.jsonwebtoken.JwtException;
import kunuz.uz.api.config.CustomUserDetails;
import kunuz.uz.api.dto.AuthorizationDTO;
import kunuz.uz.api.dto.ConfirmationDTO;
import kunuz.uz.api.dto.request.JwtDTO;
import kunuz.uz.api.dto.request.RegistrationDTO;
import kunuz.uz.api.dto.response.AuthResponseDTO;
import kunuz.uz.api.dto.response.EmailHistoryResponseDTO;
import kunuz.uz.api.dto.response.TokenDTO;
import kunuz.uz.api.entity.ProfileEntity;
import kunuz.uz.api.enums.Language;
import kunuz.uz.api.enums.ProfileRole;
import kunuz.uz.api.enums.ProfileStatus;
import kunuz.uz.api.enums.TokenType;
import kunuz.uz.api.exceptions.AppBadException;
import kunuz.uz.api.exceptions.InvalidJwtException;
import kunuz.uz.api.exceptions.TooManyRequestException;
import kunuz.uz.api.exceptions.UnauthorizedProfileException;
import kunuz.uz.api.exceptions.profile.ProfileExistsException;
import kunuz.uz.api.exceptions.profile.ProfileNotFoundException;
import kunuz.uz.api.repository.interfaces.ProfileRepository;
import kunuz.uz.api.util.LanguageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Slf4j
public class AuthService {
    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private ProfileRoleService profileRoleService;

    @Autowired
    private EmailSendingService emailSendingService;

    @Autowired
    private EmailHistoryService emailHistoryService;

    @Autowired
    private SmsSenderService smsSenderService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private MessageSource messageSource;

    public void initAdmin() {
        ProfileEntity entity = new ProfileEntity();
        entity.setName("Admin");
        entity.setSurname("Adminov");
        entity.setPassword("12345");
        entity.setVisible(true);
        entity.setStatus(ProfileStatus.ACTIVE);
        profileRepository.save(entity);
        profileRoleService.create(entity.getId(), ProfileRole.ROLE_ADMIN);
    }


    public String registration(RegistrationDTO dto) {
        // check whether profile exists and it's status is ACTIVE
        profileExistCheck(dto);
        // check whether it made too many code generation email requests
        messageAttemptsCheck(dto.getUsername());
        // create profile
        ProfileEntity profile = new ProfileEntity();
        profile.setName(dto.getName());
        profile.setSurname(dto.getSurname());
        profile.setUsername(dto.getUsername());
        profile.setPassword(bCryptPasswordEncoder.encode(dto.getPassword()));
        profile.setVisible(true);
        profile.setStatus(ProfileStatus.NOT_ACTIVE);
        profile.setPhotoId(dto.getPhotoId());
        profileRepository.save(profile);
        Long profileId = profile.getId();
        log.debug("Saved the profile info to db with profile id:{}", profileId);
        // create profile roles
        profileRoleService.create(profile.getId(), ProfileRole.ROLE_USER);
        log.debug("Saved the profile with id:{} with role ROLE_USER", profileId);
        // send sms to amail or phone
        //email history
        if (dto.getUsername().contains("@")) {
            emailSendingService.sendRegistrationStyledEmail(dto.getUsername());
        } else {
            //Eskiz Test
            smsSenderService.sendRegistrationSms(dto.getUsername().trim(), "This is test from Eskiz");
        }//confirm
        return "Tastiqlash kodi ketdi mazgi qara.";
    }

    private void profileExistCheck(RegistrationDTO dto) {
        Optional<ProfileEntity> optional = profileRepository.findByUsernameAndVisibleTrue(dto.getUsername());
        if (optional.isEmpty()) return;
        ProfileEntity existing = optional.get();
        if (!existing.getStatus().equals(ProfileStatus.NOT_ACTIVE)) {
            log.warn("Profile with username:{} already exists with status ACTIVE and someone is trying to register with it", dto.getUsername());
            throw new ProfileExistsException(
                    messageSource
                            .getMessage("auth.user.already.exists", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        profileRoleService.deleteById(existing.getId());
        profileRepository.deleteById(existing.getId()); // delete
    }

    private void messageAttemptsCheck(String username) {
        List<EmailHistoryResponseDTO> existingMails = emailHistoryService.getByEmail(username);
        if (existingMails.size() < 4) return;

        EmailHistoryResponseDTO last = existingMails.getLast();
        List<EmailHistoryResponseDTO> lastFour = existingMails.subList
                (existingMails.indexOf(last) - 3,
                        existingMails.indexOf(last));
        EmailHistoryResponseDTO first = lastFour.getFirst();
        LocalDateTime limitDate = first.getCreatedDate().plusMinutes(1);
        if (limitDate.isAfter(LocalDateTime.now())) {
            log.warn("User with username:{} made too many code generation requests (more than or equal to 4)", username);
            throw new TooManyRequestException(
                    messageSource
                            .getMessage("auth.attempts.exceeded", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase())));
        }
    }


    public void confirm(ConfirmationDTO dto) {
        Optional<ProfileEntity> existOptional = profileRepository.findByUsernameAndVisibleTrue(dto.getEmail());
        if (existOptional.isEmpty()) {
            log.warn("Profile with username:{} doesn't exist", dto.getEmail());
            throw new ProfileNotFoundException(
                    messageSource
                            .getMessage("auth.user.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        ProfileEntity profile = existOptional.get();
        if (!profile.getStatus().equals(ProfileStatus.NOT_ACTIVE)) {
            log.warn("User is in wrong status:{}", profile.getStatus());
            throw new AppBadException(
                    messageSource
                            .getMessage("auth.user.wrong.status", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        // check for sms code and time
        emailHistoryService.isSmsSentToAccount(dto.getEmail(), dto.getMessage());
        profile.setStatus(ProfileStatus.ACTIVE);
        profileRepository.save(profile);
        log.info("Confirmation for profile with id:{},username:{} is successful", profile.getId(), profile.getUsername());
    }

    public AuthResponseDTO login(AuthorizationDTO dto) {
        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
            CustomUserDetails profile = (CustomUserDetails) authentication.getPrincipal();
            AuthResponseDTO response = new AuthResponseDTO();
            response.setName(profile.getName());
            response.setSurname(profile.getSurname());
            response.setUsername(profile.getUsername());
            response.setRoleList(profile.getRoleList());
            response.setAccessToken(JwtService.accessToken(profile.getId(), profile.getUsername(), profile.getRoleList()));
            response.setRefreshToken(JwtService.refreshToken(profile.getId(), profile.getUsername(), profile.getRoleList()));
            log.info("Profile logged in with id:{}, username:{}", profile.getId(), profile.getUsername());
            return response;
        } catch (AuthenticationException e) {
            log.warn("Failed login attempt for username:{}", dto.getUsername(), e);
            throw new UnauthorizedProfileException(
                    messageSource
                            .getMessage("auth.invalid.credentials", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
    }

    public TokenDTO getNewAccessToken(String refreshToken) {
        String tempUsername;
        try {
            JwtDTO jwtDTO = JwtService.decode(refreshToken);
            if (jwtDTO.getTokenType() == null || !jwtDTO.getTokenType().equals(TokenType.REFRESH)) {
                throw new InvalidJwtException(
                        messageSource
                                .getMessage("auth.invalid.token.type", null, Locale.of(Language.EN.name().toLowerCase()))
                );
            }
            String username = jwtDTO.getUsername();
            tempUsername = username;
            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException(
                        messageSource
                                .getMessage("auth.invalid.token", null, Locale.of(Language.EN.name().toLowerCase()))
                );
            }
            Optional<ProfileEntity> optional = profileRepository.findByUsernameAndVisibleTrue(username);
            if (optional.isPresent()) {
                ProfileEntity profile = optional.get();
                TokenDTO response = new TokenDTO();
                response.setAccessToken(JwtService.accessToken(profile.getId(), profile.getUsername(), profile.getRoles()));
                response.setRefreshToken(JwtService.refreshToken(profile.getId(), profile.getUsername(), profile.getRoles()));
                return response;
            }
        } catch (JwtException | IllegalArgumentException | InvalidJwtException e) {
            log.error("Something went wrong while generating new access token and refresh token", e);
            throw new AppBadException(
                    messageSource
                            .getMessage("auth.something.went.wrong", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
        log.warn("Profile with username:{} not found. With refreshToken:{}", tempUsername, refreshToken);
        throw new ProfileNotFoundException(
                messageSource
                        .getMessage("auth.user.not.found", null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
        );
    }

}
