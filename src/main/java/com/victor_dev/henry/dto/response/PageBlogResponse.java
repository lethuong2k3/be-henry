package com.victor_dev.henry.dto.response;

import java.util.List;

public record PageBlogResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {

}
