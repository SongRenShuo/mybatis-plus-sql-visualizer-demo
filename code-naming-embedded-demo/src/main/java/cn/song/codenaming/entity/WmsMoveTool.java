package cn.song.codenaming.entity;

import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 * 移动器具（嵌入值对象，零 {@code @Column}）：component-path 下真实列是 {@code move_tool_pallet_no}。
 */
@Embeddable
public class WmsMoveTool implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 托盘号 */
    private String palletNo;

    public String getPalletNo() {
        return palletNo;
    }
}
