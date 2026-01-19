package edu.rutmiit.demo.flightapicontract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.RepresentationModel;

import java.util.List;
import java.util.Objects;

@Schema(description = "Ответ с пагинацией")
public class PagedResponse<T> extends RepresentationModel<PagedResponse<T>> {

    @Schema(description = "Содержимое страницы")
    private final List<T> content;

    @Schema(description = "Номер текущей страницы (начиная с 0)")
    private final int pageNumber;

    @Schema(description = "Размер страницы")
    private final int pageSize;

    @Schema(description = "Общее количество элементов")
    private final long totalElements;

    @Schema(description = "Общее количество страниц")
    private final int totalPages;

    @Schema(description = "Является ли страница последней")
    private final boolean last;

    public PagedResponse(List<T> content, int pageNumber, int pageSize,
                         long totalElements, int totalPages, boolean last) {
        this.content = content;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.last = last;
    }

    public List<T> getContent() {
        return content;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isLast() {
        return last;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        PagedResponse<?> that = (PagedResponse<?>) o;
        return pageNumber == that.pageNumber &&
                pageSize == that.pageSize &&
                totalElements == that.totalElements &&
                totalPages == that.totalPages &&
                last == that.last &&
                Objects.equals(content, that.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), content, pageNumber, pageSize,
                totalElements, totalPages, last);
    }

    @Override
    public String toString() {
        return "PagedResponse{" +
                "content=" + content +
                ", pageNumber=" + pageNumber +
                ", pageSize=" + pageSize +
                ", totalElements=" + totalElements +
                ", totalPages=" + totalPages +
                ", last=" + last +
                '}';
    }
}