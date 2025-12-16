package com.victor_dev.henry.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Image is required")
    private String imageUrl;

    @NotBlank(message = "Active is required")
    private String active;

    @NotBlank(message = "Status is required")
    private String status;
}
