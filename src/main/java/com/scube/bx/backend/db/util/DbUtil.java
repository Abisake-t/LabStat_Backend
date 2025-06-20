package com.scube.bx.backend.db.util;

import lombok.experimental.UtilityClass;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.stream.Collectors;

@UtilityClass
public class DbUtil {
    public static Pageable normalizeSortForNativeQueries(Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            Sort newSort = pageable.getSort().stream()
                    .map(order -> {
                        if ("id".equals(order.getProperty())) {
                            return new Sort.Order(order.getDirection(), "customer_id");
                        } else if ("uuid".equals(order.getProperty())) {
                            return new Sort.Order(order.getDirection(), "customer_uuid");
                        }
                        return order;
                    })
                    .collect(Collectors.collectingAndThen(Collectors.toList(), Sort::by));

            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), newSort);
        }

        return pageable;
    }
}
