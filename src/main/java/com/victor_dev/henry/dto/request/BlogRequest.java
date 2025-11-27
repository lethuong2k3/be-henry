package com.victor_dev.henry.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Image is required")
    private String imageURL;

    private boolean active;

    private int status;
}
