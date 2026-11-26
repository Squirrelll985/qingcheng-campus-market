package com.qingcheng.campusmarket.dto;

import lombok.Data;

@Data
public class ProductQuery {
    private String keyword;
    private Long categoryId;
    private String conditionLevel;
    private String minPrice;
    private String maxPrice;
    private Integer days;
    private String sort = "comprehensive";
    private Long sellerId;
    private String status;
    private Integer page = 1;
    private Integer pageSize = 12;
    private Boolean fulltext = Boolean.TRUE;
    private Long viewerId;

    public int getOffset() {
        int p = page == null || page < 1 ? 0 : page - 1;
        int size = pageSize == null ? 12 : Math.min(Math.max(pageSize, 1), 60);
        return p * size;
    }

    public int getLimit() {
        return pageSize == null ? 12 : Math.min(Math.max(pageSize, 1), 60);
    }
}
