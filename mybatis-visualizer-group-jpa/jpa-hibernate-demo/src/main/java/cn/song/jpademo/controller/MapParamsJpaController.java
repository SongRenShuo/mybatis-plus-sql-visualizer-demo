package cn.song.jpademo.controller;

import cn.song.jpademo.entity.UserEntity;
import cn.song.jpademo.service.MapParamsJpaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Map 参数（{@code 属性_算子} 键）JPA 用例入口。
 * <p>
 * 与模块其它 demo 一致，写路径也走 GET 端点，方便浏览器 / 插件预览直接触发；
 * 真正需要静态还原 SQL 的锚点在
 * {@link cn.song.jpademo.service.impl.MapParamsJpaServiceImpl}。
 *
 * @author SongRenShuo
 */
@RestController
@RequestMapping("/jpa/map-params")
public class MapParamsJpaController {

    @Resource
    private MapParamsJpaService mapParamsJpaService;

    /**
     * 基础算子：eq / like / in / between / isNull / orderBy
     */
    @GetMapping("/findAllByParams")
    public List<UserEntity> findAllByParams(String username, Integer status, Integer minAge, Integer maxAge) {
        return mapParamsJpaService.findAllByParams(username, status, minAge, maxAge,
                Arrays.asList(0, 1, 2), Collections.singletonList(1L));
    }

    /**
     * 扩展算子：ne / gt / ge / lt / le / like 族 / notIn / isNotNull / asc
     */
    @GetMapping("/findAllByParamsRich")
    public List<UserEntity> findAllByParamsRich(String username, Integer status, Integer minAge, Integer maxAge) {
        return mapParamsJpaService.findAllByParamsRich(username, status, minAge, maxAge);
    }

    /**
     * 局部变量 put 形态
     */
    @GetMapping("/findAllByParamsByVariables")
    public List<UserEntity> findAllByParamsByVariables(String username, Integer status, Integer minAge,
                                                       Integer maxAge) {
        return mapParamsJpaService.findAllByParamsByVariables(username, status, minAge, maxAge);
    }

    /**
     * COUNT
     */
    @GetMapping("/countByParams")
    public long countByParams(Integer status, Integer minAge) {
        return mapParamsJpaService.countByParams(status, minAge);
    }

    /**
     * PAGE
     */
    @GetMapping("/pageByParams")
    public List<UserEntity> pageByParams(Integer status, int page, int size) {
        return mapParamsJpaService.pageByParams(status, page, size);
    }

    /**
     * DELETE：{@code id_in} 条件
     */
    @GetMapping("/deleteByParams")
    public int deleteByParams(Long id, Integer status) {
        return mapParamsJpaService.deleteByParams(Collections.singletonList(id), status);
    }

    /**
     * UPDATE：WHERE Map + SET Map
     */
    @GetMapping("/updateByParams")
    public int updateByParams(Integer maxAge, Integer newStatus, String newEmail) {
        return mapParamsJpaService.updateByParams(maxAge, newStatus, newEmail);
    }
}