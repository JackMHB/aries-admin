package com.aries.admin.common.dto;

import lombok.Data;

/**
 * 图片信息DTO
 *
 * @author Aries
 * @version 1.0
 * @date 2025-01-07
 */
@Data
public class ImageInfoDto {
    
    private String extname;
    
    private ImageDetail image;
    
    private String path;
    
    private Long size;
    
    private String fileID;
    
    private String url;
    
    private Long uuid;
    
    private String status;
    
    /**
     * 图片详细信息
     */
    @Data
    public static class ImageDetail {
        private Integer width;
        
        private Integer height;
        
        private String location;
    }
} 
