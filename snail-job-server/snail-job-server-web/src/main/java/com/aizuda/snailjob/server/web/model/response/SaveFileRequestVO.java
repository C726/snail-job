package com.aizuda.snailjob.server.web.model.response;

import lombok.Data;

@Data
public class SaveFileRequestVO {

    private String fileName;
    private String filePath;
    private String content;

}
