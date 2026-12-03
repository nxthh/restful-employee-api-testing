package co.istad.restfulemployeeapi.dto.media;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Every field is optional: fields that are omitted (null) keep their current value.
 * Fields that are provided must still be valid.
 */
public record UpdateMediaRequest(

        @Pattern(regexp = ".*\\S.*", message = "File name must not be blank")
        @Size(max = 255, message = "File name must not exceed 255 characters")
        String fileName,

        @Pattern(regexp = ".*\\S.*", message = "Content type must not be blank")
        @Size(max = 100, message = "Content type must not exceed 100 characters")
        String contentType,

        @PositiveOrZero(message = "Size must be 0 or greater")
        Long size,

        @Pattern(regexp = ".*\\S.*", message = "URL must not be blank")
        @Size(max = 500, message = "URL must not exceed 500 characters")
        String url

) {
}
