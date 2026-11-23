package cn.song.mpjdemo.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 设备联查结果 DTO（复刻用户现场 {@code ExpPreMasterFileDTO} 的用法）。
 *
 * @author SongRenShuo
 */
@Data
public class ExpPreMasterFileDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String deviceName;

    private Integer stationId;

    private String deviceType;
}
