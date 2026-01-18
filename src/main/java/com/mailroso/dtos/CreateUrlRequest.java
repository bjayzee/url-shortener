package com.mailroso.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class CreateUrlRequest {

    @NotBlank(message = "URL is required")
    @URL
    @Size(max = 2048)
    private String longUrl;
}
