package cn.song.mpjdemo.service.impl;

import cn.song.mpjdemo.dto.UserDTO;
import cn.song.mpjdemo.entity.AddressDO;
import cn.song.mpjdemo.entity.AreaDO;
import cn.song.mpjdemo.entity.UserDO;
import cn.song.mpjdemo.mapper.UserMapper;
import cn.song.mpjdemo.service.UserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.toolkit.JoinWrappers;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.github.yulichang.wrapper.enums.DefaultFuncEnum;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 用户联查服务实现类
 * 集中编写 MPJ 各种联表调用链，供 mybatis-plus-sql-visualizer 插件预览 SQL
 *
 * @author SongRenShuo
 */
@Service("userService")
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    /**
     * 三表联查：selectAll + select + selectAs + leftJoin + rightJoin + innerJoin
     * SELECT t.id, t.name, t.age, t1.tel, t1.address, t2.province, t2.city AS city
     * FROM user t LEFT JOIN user_address t1 ON t1.user_id = t.id
     * INNER JOIN area t2 ON t2.id = t1.area_id
     * WHERE t.id = 1 AND t1.tel LIKE '1%'
     */
    @Override
    public List<UserDTO> selectJoinList() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(UserDO.class)
                .select(AddressDO::getTel)
                .selectAs(AddressDO::getAddress, UserDTO::getAddress)
                .select(AreaDO::getProvince, AreaDO::getCity)
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .rightJoin(AreaDO.class, AreaDO::getId, AddressDO::getAreaId)
                .eq(UserDO::getId, 1)
                .like(AddressDO::getTel, "1");
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }

    /**
     * join 多条件 on + ext 扩展条件
     * 左连接带额外 ON 条件（ext -> ext.eq(...)）
     */
    @Override
    public List<UserDTO> selectJoinWithOnCondition() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(UserDO.class)
                .select(AddressDO::getTel, AddressDO::getAddress)
                .leftJoin(AddressDO.class, on -> on
                        .eq(AddressDO::getUserId, UserDO::getId)
                        .eq(AddressDO::getStatus, 1))
                .leftJoin(AreaDO.class, AreaDO::getId, AddressDO::getAreaId, ext -> ext
                        .eq(AreaDO::getCity, "杭州"))
                .eq(UserDO::getSex, 1);
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }

    /**
     * selectCollection 一对多映射：user → 地址集合
     */
    @Override
    public List<UserDTO> selectJoinCollection() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(UserDO.class)
                .selectCollection(AddressDO.class, UserDTO::getAddressList)
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .eq(UserDO::getId, 1);
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }

    /**
     * 子查询 join（MConsumer 形态：leftJoin(Class, t -> t.setAlias(...).selectAll().ge(...), 左列, 右列)）
     */
    @Override
    public List<UserDTO> selectJoinSubQuery() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(UserDO.class)
                .select(AddressDO::getTel)
                .leftJoin(AddressDO.class, t -> t
                                .setAlias("addr")
                                .selectAll()
                                .ge(AddressDO::getStatus, 0),
                        AddressDO::getUserId, UserDO::getId)
                .eq(UserDO::getId, 1);
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }

    /**
     * from 子查询主表（from(from -> from.selectAll().ge(...).last("LIMIT 10"))）
     */
    @Override
    public List<UserDTO> selectJoinFrom() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll()
                .from(from -> from
                        .selectAll()
                        .ge(UserDO::getId, 0)
                        .last("LIMIT 10"))
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .ge(UserDO::getId, 0);
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }

    /**
     * around + setTableName + pageByMain 综合分页
     * - setTableName：动态表名（演示写法，实际按业务传入表名后缀）
     * - pageByMain：按主表分页
     */
    @Override
    public IPage<UserDTO> selectJoinPage(Page<UserDTO> page) {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(UserDO.class)
                .select(AddressDO::getTel)
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .setTableName(name -> name + "_2026")
                .eq(UserDO::getId, 1)
                .around("/* hint */ ", " /* end */");
        return userMapper.selectJoinPage(page, UserDTO.class, wrapper);
    }

    /**
     * selectFunc 聚合 + groupBy + having
     */
    @Override
    public List<Map<String, Object>> selectJoinFunc() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .select(UserDO::getSex)
                .selectFunc(DefaultFuncEnum.COUNT, UserDO::getId, "cnt")
                .selectFunc(DefaultFuncEnum.SUM, UserDO::getAge, "ageSum")
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .groupBy(UserDO::getSex)
                .having("count(*) > 1")
                .orderByAsc(UserDO::getSex);
        return userMapper.selectJoinMaps(wrapper);
    }

    /**
     * updateJoin 联表更新（MPJUpdateWrapper）
     * UPDATE user t LEFT JOIN user_address t1 ON t1.user_id = t.id
     * SET t1.status = 1 WHERE t.id = 1
     */
    @Override
    public int updateJoin() {
        return userMapper.updateJoin(null, JoinWrappers.update(UserDO.class)
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .set(AddressDO::getStatus, 1)
                .eq(UserDO::getId, 1));
    }

    /**
     * deleteJoin 联表删除（MPJDeleteWrapper）
     * DELETE t1, t FROM user t LEFT JOIN user_address t1 ON t1.user_id = t.id WHERE t.id = 1
     */
    @Override
    public int deleteJoin() {
        return userMapper.deleteJoin(JoinWrappers.delete(UserDO.class)
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .deleteAll()
                .eq(UserDO::getId, 1));
    }

    /**
     * fill 填充用例（MPJ 1.5.1+，插件 fill 测试对齐 1.5.x）
     * fill 系列：fill(field, tagField)、fill(field, oneClass, tagField)、
     * fill(field, oneField, tagField)、fill(field, oneClass, tagField, consumer)
     * 语义：以 field 取到的值为 IN 条件，查询 oneClass/oneField 所在表，回填到 tagField
     */
    @Override
    public List<UserDTO> selectFill() {
        // fill 的源字段与回填字段均须指向结果类型 UserDTO（fill 会反射回填到查询结果对象上）
        // 二参 fill(源字段, 回填字段) 会按回填字段泛型(List<AddressDTO>)推断关联表，
        // 而 AddressDTO 无 Mapper，故此处一律显式指定关联实体 AddressDO。
        // 方式二（3 参 oneClass）：fill(源字段, 关联实体类, 回填字段)
        List<UserDTO> list = userMapper.selectJoinList(UserDTO.class,
                JoinWrappers.lambda(UserDO.class)
                        .selectAll(UserDO.class)
                        .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                        .fill(UserDTO::getId, AddressDO.class, UserDTO::getAddressList));
        // 方式三（3 参 oneField）：fill(源字段, 关联表外键字段, 回填字段)
        userMapper.selectJoinList(UserDTO.class,
                JoinWrappers.lambda(UserDO.class)
                        .selectAll(UserDO.class)
                        .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                        .fill(UserDTO::getId, AddressDO::getUserId, UserDTO::getAddressList));
        // 方式四（4 参 + consumer）：fill(源字段, 关联实体类, 回填字段, w -> w.eq(...))
        userMapper.selectJoinList(UserDTO.class,
                JoinWrappers.lambda(UserDO.class)
                        .selectAll(UserDO.class)
                        .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                        .fill(UserDTO::getId, AddressDO.class, UserDTO::getAddressList,
                                w -> w.eq(AddressDO::getStatus, 1)));
        return list;
    }

    /**
     * 验收靶子 D294/D303：selectAll(关联实体.class) 按实体展开列。
     * 验证点：主表 selectAll(UserDO.class) + 关联表 selectAll(AddressDO.class) 同时存在时，
     * 预览的 SELECT 列必须按各自实体展开成 t.*（主表列）+ t1.*（联表列），
     * 不得只展开主表、把关联实体的 selectAll 吞掉。
     * 期望形态：SELECT t.id, t.name, … , t1.id, t1.user_id, t1.tel, … FROM user t
     * LEFT JOIN user_address t1 ON t1.user_id = t.id WHERE t.id = 1
     */
    @Override
    public List<UserDTO> selectAllJoinedEntity() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(UserDO.class)
                .selectAll(AddressDO.class)
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .eq(UserDO::getId, 1);
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }

    /**
     * 验收靶子 D294/D303：selectAll(关联实体.class, "别名") 的第二参是「表别名」而不是「列前缀」。
     * 验证点：预览应渲染成 a.id, a.user_id, a.tel, …，此前会误把别名拼成列名前缀（如 t.aid 这类错形态）。
     * 期望形态：SELECT a.id, a.user_id, a.tel, … FROM user t
     * LEFT JOIN user_address a ON a.user_id = t.id WHERE t.id = 1
     */
    @Override
    public List<UserDTO> selectAllWithTableAlias() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(AddressDO.class, "a")
                .leftJoin(AddressDO.class, "a", AddressDO::getUserId, UserDO::getId)
                .eq(UserDO::getId, 1);
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }

    /**
     * 验收靶子 D294/D303 对照：单表 selectAll(UserDO.class) 且无 join。
     * 验证点：无关联表时仍按主表默认别名 t 展开（t.id, t.name, t.age, t.sex, t.head_img），
     * 用于确认「按实体展开」逻辑不会因为缺少联表而退化。
     */
    @Override
    public List<UserDTO> selectAllAliasedNoJoin() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(UserDO.class);
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }

    /**
     * 验收靶子（可选）：selectFilter(Class, Predicate) 过滤 selectAll 展开的列。
     * 验证点：selectAll(AddressDO.class) 之后 selectFilter 排除 id 列，
     * 预览的关联表列里应缺少 t1.id，其余列照常展开。
     */
    @Override
    public List<UserDTO> selectAllFilteredColumns() {
        MPJLambdaWrapper<UserDO> wrapper = JoinWrappers.lambda(UserDO.class)
                .selectAll(UserDO.class)
                .selectAll(AddressDO.class)
                .selectFilter(AddressDO.class, s -> !"id".equals(s.getColumn()))
                .leftJoin(AddressDO.class, AddressDO::getUserId, UserDO::getId)
                .eq(UserDO::getId, 1);
        return userMapper.selectJoinList(UserDTO.class, wrapper);
    }
}
