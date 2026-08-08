package com.eventaccess.util;

import com.eventaccess.dto.common.PageResponse;
import java.util.function.Function;
import org.springframework.data.domain.Page;

public final class PageMapper {

    private PageMapper() {
    }

    public static <S, T> PageResponse<T> toResponse(Page<S> page, Function<S, T> mapper) {
        return new PageResponse<>(
            page.map(mapper).getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages()
        );
    }
}
