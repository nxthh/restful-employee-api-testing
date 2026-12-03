package co.istad.restfulemployeeapi.controller;

import co.istad.restfulemployeeapi.dto.media.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.media.MediaResponse;
import co.istad.restfulemployeeapi.dto.media.UpdateMediaRequest;
import co.istad.restfulemployeeapi.service.MediaService;
import co.istad.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/medias")
public class MediaController {

    private final MediaService mediaService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse createMedia(
            @Valid @RequestBody CreateMediaRequest request
    ) {
        return mediaService.createMedia(request);
    }

    @GetMapping
    public PageResponse<MediaResponse> getAllMedia(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String direction
    ) {
        return mediaService.getAllMedia(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public MediaResponse getMediaById(@PathVariable Long id) {
        return mediaService.getMediaById(id);
    }

    @PutMapping("/{id}")
    public MediaResponse updateMediaById(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMediaRequest request
    ) {
        return mediaService.updateMediaById(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMediaById(@PathVariable Long id) {
        mediaService.deleteMediaById(id);
    }

    @GetMapping("/name/{name}")
    public MediaResponse getMediaByName(@PathVariable String name) {
        return mediaService.getMediaByName(name);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse uploadSingle(@RequestPart("file") MultipartFile file) {
        return mediaService.uploadSingle(file);
    }

    @PostMapping(value = "/multiple",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public List<MediaResponse> uploadMultiple(@RequestPart("files") List<MultipartFile> file) {
        return mediaService.uploadMultiple(file);
    }

}
