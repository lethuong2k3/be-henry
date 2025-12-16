package com.victor_dev.henry.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class SearchBlogRequest {
    private String search;
    private String status;
    private String active;
    @PositiveOrZero(message = "Page must be >= 0")
    private int page;
    @PositiveOrZero(message = "Page must be > 0")
    private int size;
    private String sortBy;
    private String direction;
}
