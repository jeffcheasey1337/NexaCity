package com.nexacity.app.model;
import java.util.List;
public class PagedResult<T> {
    public List<T> items;
    public List<T> content;
    public int total, page, size, totalPages;
    public boolean hasNext;
    public List<T> getItems() {
        return items != null ? items : content;
    }
}