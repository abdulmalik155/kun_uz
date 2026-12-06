package kunuz.uz.api.dto.response;

public record ProfileShortInfo(
        Long id,
        String name,
        String surname,
        AttachResponseDTO photo
) {
}
