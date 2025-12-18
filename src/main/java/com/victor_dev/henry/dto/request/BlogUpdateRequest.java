package com.victor_dev.henry.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BlogUpdateRequest<T> {

    @NotEmpty
    private List<Long> ids;

    private T value;
}
