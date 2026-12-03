package co.istad.restfulemployeeapi.service;

import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import co.istad.restfulemployeeapi.utils.PageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaService {

    MediaResponse createMedia(CreateMediaRequest request);

    PageResponse<MediaResponse> getAllMedia(
            int page, int size, String sortBy, String direction
    );

    MediaResponse getMediaById(Long id);

    MediaResponse updateMediaById(Long id, UpdateMediaRequest request);

    void deleteMediaById(Long id);

    MediaResponse uploadSingle(
            MultipartFile file
    );

    MediaResponse getMediaByName(
            String name
    );

    List<MediaResponse> uploadMultiple(List<MultipartFile> file);
}
