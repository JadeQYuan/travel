package com.travel.util;

import com.travel.dto.PageResult;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class PageUtil {

    public static <T> PageResult<T> createPageResult(
            Supplier<List<T>> dataSupplier,
            Supplier<Long> countSupplier,
            int page,
            int size) {
        int offset = (page - 1) * size;
        List<T> records = dataSupplier.get();
        long total = countSupplier.get();
        return new PageResult<>(records, total, page, size);
    }

    public static <T, R> PageResult<R> createPageResult(
            Supplier<List<T>> dataSupplier,
            Supplier<Long> countSupplier,
            Function<T, R> converter,
            int page,
            int size) {
        List<T> records = dataSupplier.get();
        long total = countSupplier.get();
        List<R> dtos = records.stream()
                .map(converter)
                .collect(Collectors.toList());
        return new PageResult<>(dtos, total, page, size);
    }

    public static int calculateOffset(int page, int size) {
        return (page - 1) * size;
    }
}
