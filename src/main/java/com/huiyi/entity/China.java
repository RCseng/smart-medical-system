package com.huiyi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("china")
public class China {
    private Integer id;
    private String name;
    private Integer parentId;
}
