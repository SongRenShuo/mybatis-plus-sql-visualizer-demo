package cn.song.customwrapperdemo.controller;

import cn.song.customwrapperdemo.customwrapper.CustomJoinWrapper;
import cn.song.customwrapperdemo.customwrapper.DeviceJoinRepository;
import cn.song.customwrapperdemo.dto.DeviceStationDTO;
import cn.song.customwrapperdemo.entity.DeviceInfoEntity;
import cn.song.customwrapperdemo.service.DeviceJoinQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 自研 Wrapper 分层 + Service 封装复现端点（D256）。
 *
 * <p>用途：让插件在<b>运行时</b>捕获真实 SQL 与调用栈，验证「跳转到 Java 源码」的选主位置。</p>
 *
 * <ul>
 *   <li>{@code /custom/device/list}：业务 Service → Repository → FrameworkServiceImpl 转发（三层）</li>
 *   <li>{@code /custom/device/withJoin}：同上 + leftJoin/select</li>
 *   <li>{@code /custom/device/official}：官方 wrapper + Mapper 直调（对照组）</li>
 *   <li>{@code /custom/device/frameworkDirect}：Controller 直接调 Repository（跳过业务 Service，
 *       用于观察「最深业务帧 = 框架转发层」时的跳转落点）</li>
 * </ul>
 *
 * @author SongRenShuo
 */
@RestController
@RequestMapping("/custom/device")
public class DeviceJoinController {

    @Resource
    private DeviceJoinQueryService deviceJoinQueryService;

    @Resource
    private DeviceJoinRepository deviceJoinRepository;

    /** 业务层 → Repository 封装（现场结构原样）。 */
    @GetMapping("/list")
    public List<DeviceStationDTO> list(@RequestParam(defaultValue = "1") Integer schemeId) {
        return deviceJoinQueryService.queryDeviceList(schemeId);
    }

    /** 联表形态（leftJoin + select）。 */
    @GetMapping("/withJoin")
    public List<DeviceStationDTO> withJoin(@RequestParam(defaultValue = "1") Integer schemeId) {
        return deviceJoinQueryService.queryDeviceListWithJoin(schemeId);
    }

    /** 对照组：官方 wrapper + Mapper 直调。 */
    @GetMapping("/official")
    public List<DeviceStationDTO> official(@RequestParam(defaultValue = "1") Integer schemeId) {
        return deviceJoinQueryService.queryDeviceListOfficialWrapper(schemeId);
    }

    /**
     * Controller 直接调 Repository：栈上最深业务帧是 {@code FrameworkServiceImpl.selectJoinList}
     * 转发方法，用于对比「未配 skip 前缀」时的跳转落点。
     */
    @GetMapping("/frameworkDirect")
    public List<DeviceStationDTO> frameworkDirect(@RequestParam(defaultValue = "1") Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        wrapper.ne(DeviceInfoEntity::getStationId, 0);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }
}