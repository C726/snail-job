package com.aizuda.snailjob.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * @author: xiaowoniu
 * @date : 2024-01-03
 * @since : 2.6.0
 */
@AllArgsConstructor
@Getter
public enum ContentTypeEnum {

    JSON(1, "application/json"),
    FORM(2, "application/x-www-form-urlencoded");

    private final Integer type;
    private final String mediaType;

    public static ContentTypeEnum valueOf(Integer type) {
        for (ContentTypeEnum contentTypeEnum : values()) {
            if (contentTypeEnum.getType().equals(type)) {
                return contentTypeEnum;
            }
        }

        return ContentTypeEnum.JSON;
    }
}
