package cn.song.gaussmultib.controller;

import cn.song.gaussmultib.entity.GmItem;
import cn.song.gaussmultib.mapper.GmItemMapper;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 模块 B 的接口。构造器注入 Mapper；pulse 用于连续制造 SQL 日志，供插件捕获。
 */
@RestController
public class GmItemController {

    private final GmItemMapper gmItemMapper;

    public GmItemController(GmItemMapper gmItemMapper) {
        this.gmItemMapper = gmItemMapper;
    }

    @GetMapping("/item/list")
    public List<GmItem> list() {
        return gmItemMapper.selectList(null);
    }

    @GetMapping("/item/detail/{id}")
    public GmItem detail(@PathVariable Long id) {
        return gmItemMapper.selectById(id);
    }

    @PostMapping("/item/create")
    public Map<String, Object> create(@RequestParam String name) {
        GmItem item = new GmItem();
        item.setItemName(name);
        item.setStatus(1);
        gmItemMapper.insert(item);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", item.getId());
        return body;
    }

    @DeleteMapping("/item/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        int rows = gmItemMapper.deleteById(id);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("deleted", rows);
        return body;
    }

    /**
     * 连续触发 times 次 selectList，每次一条 SQL；用于反复制造日志，
     * 观察第二个模块启动后本模块的 SQL 是否仍被插件捕获。
     */
    @GetMapping("/item/pulse")
    public Map<String, Object> pulse(@RequestParam(defaultValue = "5") int times) {
        long count = 0;
        int actual = 0;
        for (int i = 0; i < times; i++) {
            count = gmItemMapper.selectList(null).size();
            actual++;
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("module", "B");
        body.put("times", actual);
        body.put("count", count);
        return body;
    }

    /** 探活：同时回一次真实查询，确认数据源可用。 */
    @GetMapping("/healthz")
    public Map<String, Object> healthz() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("module", "B");
        body.put("port", 8092);
        body.put("count", gmItemMapper.selectCount(null));
        return body;
    }
}
