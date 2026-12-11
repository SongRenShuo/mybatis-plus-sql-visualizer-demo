package cn.song.jdk16demo.service;

import cn.song.jdk16demo.entity.User;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.Date;

/**
 * 验收夹具（UI acceptance fixture）：运行时布尔条件首参。
 *
 * 这两条链是 2026-11-29 修复的原点 —— 修复前 condition 首参被当成列名，
 * 整条链判 unresolved 且不出 SQL。可删除，仅用于 UI 走查。
 */
public class RuntimeFlagAcceptanceFixture {

    /** 形态一：方法调用（StringUtils.hasText 的同构写法，避免引入依赖）。 */
    public LambdaQueryWrapper<User> byName(String name) {
        return new LambdaQueryWrapper<User>()
                .eq(name != null && !name.isEmpty(), User::getName, name)
                .isNull(name == null, User::getEmail);
    }

    /** 形态二：比较式首参 + 一元方法。 */
    public LambdaQueryWrapper<User> byStatusAndAge(Integer status, Integer age) {
        return new LambdaQueryWrapper<User>()
                .eq(status != null, User::getStatus, status)
                .isNull(age != null, User::getAge);
    }

    /** 对照组：字面量首参（应分别标「恒真」/「恒假」）。 */
    public LambdaQueryWrapper<User> literalFlags() {
        return new LambdaQueryWrapper<User>()
                .eq(true, User::getStatus, 0)
                .eq(false, User::getAge, 18);
    }

    /**
     * A6 防过度修复：字符串首参是**列名**（MP 自己的字符串形态），不是布尔前缀。
     * 剥掉它会把 start 读成列名。
     */
    public LambdaQueryWrapper<User> stringColumnBetween(Date start, Date end) {
        return new LambdaQueryWrapper<User>()
                .between("created_time", start, end);
    }

    /**
     * A7 note 去重：同一 (key, detail) 重复出现时只应出一行。
     * 两条条件的运行时首参文本完全相同，note detail 也完全相同；SQL 仍应正常出两条。
     */
    public LambdaQueryWrapper<User> duplicateRuntimeFlag(String check, String a, String b) {
        return new LambdaQueryWrapper<User>()
                .eq(check != null, User::getName, a)
                .eq(check != null, User::getName, b);
    }
}
