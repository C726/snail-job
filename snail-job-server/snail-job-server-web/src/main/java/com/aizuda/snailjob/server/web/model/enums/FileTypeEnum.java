package com.aizuda.snailjob.server.web.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum FileTypeEnum {

    FILE(1),
    DIRECTORY(2);

    private final int type;
}
