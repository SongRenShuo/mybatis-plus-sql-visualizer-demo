package cn.song.gaussmultib.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 复验实体：列名走 map-underscore-to-camel-case 映射，不写 @TableField。
 * GaussDB 里未加引号的标识符会转小写，表名、列名全小写即可。
 */
@TableName("gm_item_b")
public class GmItem {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String itemName;

    private Integer status;

    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
