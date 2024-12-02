package com.aizuda.snailjob.server.web.model.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SaveFileRequestVO {

    private String fileName;
    private String filePath;
    private String content;

}
