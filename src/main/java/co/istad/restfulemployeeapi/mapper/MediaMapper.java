package co.istad.restfulemployeeapi.mapper;

import co.istad.restfulemployeeapi.domain.Media;
import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface MediaMapper {

    // Map from Domain to DTO
    MediaResponse toResponse(Media media);

    // Map from DTO to Domain
    Media fromCreateRequest(CreateMediaRequest request);

    // Copy only the non-null fields of the request onto the existing entity
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Media media,
                      UpdateMediaRequest request);

}
