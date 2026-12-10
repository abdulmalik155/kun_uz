package kunuz.uz.api.service;

import kunuz.uz.api.dto.request.TagRequestDTO;
import kunuz.uz.api.dto.response.TagShortDTO;
import kunuz.uz.api.entity.TagEntity;
import kunuz.uz.api.repository.interfaces.TagRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
@Slf4j
public class TagService {

    @Autowired
    private TagRepository repository;

    public void create(TagRequestDTO dto) {
        String name = dto.getName();
        name = name.replaceAll("[^#]", "");
        if(name.length() > 1){
            throw new IllegalArgumentException("Invalid tag name");
        }
        if(repository.findByName(dto.getName().trim()).isPresent()){
            throw new IllegalArgumentException("This tag already exists");
        }

        TagEntity entity = new TagEntity();
        entity.setName(dto.getName().trim());
        repository.save(entity);
    }

    public List<TagShortDTO> list() {
        List<TagShortDTO> list = new LinkedList<>();
        for (TagEntity entity : repository.findAll()) {
            TagShortDTO dto = new TagShortDTO();
            dto.setId(entity.getId());
            dto.setName(entity.getName());
            list.add(dto);
        }
        return list;
    }
}
