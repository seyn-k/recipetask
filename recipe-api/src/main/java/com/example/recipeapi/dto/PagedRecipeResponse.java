package com.example.recipeapi.dto;

import lombok.Data;
import java.util.List;

@Data
public class PagedRecipeResponse<T> {
    private int page;
    private int limit;
    private long total;
    private List<T> data;

    public PagedRecipeResponse(int page, int limit, long total, List<T> data) {
        this.page = page;
        this.limit = limit;
        this.total = total;
        this.data = data;
    }
}