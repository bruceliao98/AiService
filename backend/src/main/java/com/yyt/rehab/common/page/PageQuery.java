package com.yyt.rehab.common.page;

import lombok.Data;

@Data
public class PageQuery {
    private Integer current = 1;
    private Integer size = 10;

    public <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> toPage() {
        return new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                current == null ? 1 : current, size == null ? 10 : size);
    }
}
