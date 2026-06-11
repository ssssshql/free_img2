package com.freeimg.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("daily_usage")
public class DailyUsage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDate usageDate;
    private Integer generateCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
