package com.freeimg.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("image_record")
public class ImageRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String prompt;
    private String imageUrl;
    private String thumbnailUrl;
    private String model;
    private Integer type;
    private Integer visibility;
    private Integer likeCount;
    private Integer viewCount;
    private String sourceImageUrl;
    private String extParams;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
