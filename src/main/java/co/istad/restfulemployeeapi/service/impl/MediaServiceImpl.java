package co.istad.restfulemployeeapi.service.impl;

import co.istad.restfulemployeeapi.domain.Media;
import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import co.istad.restfulemployeeapi.mapper.MediaMapper;
import co.istad.restfulemployeeapi.repository.MediaRepository;
import co.istad.restfulemployeeapi.service.MediaService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    private final MediaRepository mediaRepository;
    private final MediaMapper mediaMapper;

    @Value("${media.location}")
    private String mediaLocation;

    @Value("${media.client-url}")
    private String clientUrl;

    @Value("${media.base-url}")
    private String baseUrl;

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");

    private static final List<String> SORTABLE_FIELDS =
            List.of("id", "fileName", "contentType", "size", "createdAt", "updatedAt");

    @Override
    public MediaResponse createMedia(CreateMediaRequest request) {

        Media media = mediaMapper.fromCreateRequest(request);

        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    @Override
    public PageResponse<MediaResponse> getAllMedia(
            int page, int size, String sortBy, String direction) {

        if (page < 0 || size < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    """
                            Invalid Page Request.
                            Page must be 0 or greater and Size must be greater than 0."""
            );
        }

        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sortBy. Allowed values: " + String.join(", ", SORTABLE_FIELDS)
            );
        }

        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid direction. Allowed values: asc, desc"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.fromString(direction), sortBy)
        );

        Page<Media> medias = mediaRepository.findAll(pageable);

        return PageResponse.<MediaResponse>builder()
                .content(medias.getContent().stream().map(mediaMapper::toResponse).toList())
                .pageNumber(medias.getNumber())
                .size(medias.getSize())
                .totalElements(medias.getTotalElements())
                .totalPages(medias.getTotalPages())
                .build();
    }

    @Override
    public MediaResponse getMediaById(Long id) {
        return mediaMapper.toResponse(findById(id));
    }

    @Transactional
    @Override
    public MediaResponse updateMediaById(Long id, UpdateMediaRequest request) {

        Media media = findById(id);

        mediaMapper.updateEntity(media, request);

        // saveAndFlush so the response already carries the refreshed updatedAt
        return mediaMapper.toResponse(mediaRepository.saveAndFlush(media));
    }

    @Override
    public void deleteMediaById(Long id) {
        mediaRepository.delete(findById(id));
    }

    @Override
    public MediaResponse uploadSingle(MultipartFile file) {

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPEG and PNG are allowed."
            );
        }

        try {
//        1. Extract Extension
            String extension = StringUtils.getFilenameExtension(
                    file.getOriginalFilename()
            );
//        2. Generate New Name
            String newName = UUID.randomUUID().toString() + "." + extension;

//        3. Copy to Media Location
            Path uploadPath = Path.of(mediaLocation)
                    .toAbsolutePath()
                    .normalize();

            Path target = uploadPath.resolve(newName);

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

//        4. Save the media record
            return this.createMedia(
                    new CreateMediaRequest(
                            newName,
                            file.getContentType(),
                            Files.size(target),
                            baseUrl + clientUrl + "/" + newName
                    )
            );

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to upload media"
            );
        }
    }

    @Override
    public MediaResponse getMediaByName(String name) {

        try {
            Path uploadPath = Path.of(mediaLocation)
                    .toAbsolutePath()
                    .normalize();

            Path target = uploadPath.resolve(name).normalize();

            if (!target.startsWith(uploadPath) || !Files.isRegularFile(target)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media has not been found"
                );
            }

            String contentType = Files.probeContentType(target);

            long size = Files.size(target);

            return MediaResponse.builder()
                    .fileName(name)
                    .contentType(contentType)
                    .size(size)
                    .url(
                            baseUrl + clientUrl + "/" + target.getFileName()
                    )
                    .build();

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to get media"
            );
        }

    }

    @Override
    public List<MediaResponse> uploadMultiple(List<MultipartFile> files) {

        List<MediaResponse> mediaResponses = new ArrayList<>();

        files.forEach(
                file -> {
                    mediaResponses.add(
                            this.uploadSingle(file)
                    );
                }
        );

        return mediaResponses;

    }

    private Media findById(Long id) {
        return mediaRepository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Media has not been found"
                        )
                );
    }

}
