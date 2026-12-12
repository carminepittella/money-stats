package carmine.pittella.home.mapper;

import java.util.List;

public interface BaseMappingMapstruct<DTO, ENTITY> {

    DTO toDto (ENTITY entity);

    List<DTO> toDtoList (List<ENTITY> entityList);
}
