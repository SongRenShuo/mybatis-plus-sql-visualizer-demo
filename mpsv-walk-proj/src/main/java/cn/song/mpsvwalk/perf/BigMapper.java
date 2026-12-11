package cn.song.mpsvwalk.perf;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * Large mapper interface: 200 methods, half carrying annotation SQL,
 * half implemented by the sibling XML. Used to measure definition latency and
 * gutter marker cost on a file that is big enough to matter.
 */
public interface BigMapper {

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById001(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus001(BigEntity row);

    BigEntity selectById002(@Param("id") Long id);

    List<BigEntity> listByStatus002(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById003(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus003(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById004(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus004(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById005(@Param("id") Long id);

    List<BigEntity> listByStatus005(@Param("status") Integer status);

    BigEntity selectById006(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus006(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById007(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus007(BigEntity row);

    BigEntity selectById008(@Param("id") Long id);

    List<BigEntity> listByStatus008(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById009(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus009(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById010(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus010(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById011(@Param("id") Long id);

    List<BigEntity> listByStatus011(@Param("status") Integer status);

    BigEntity selectById012(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus012(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById013(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus013(BigEntity row);

    BigEntity selectById014(@Param("id") Long id);

    List<BigEntity> listByStatus014(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById015(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus015(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById016(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus016(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById017(@Param("id") Long id);

    List<BigEntity> listByStatus017(@Param("status") Integer status);

    BigEntity selectById018(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus018(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById019(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus019(BigEntity row);

    BigEntity selectById020(@Param("id") Long id);

    List<BigEntity> listByStatus020(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById021(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus021(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById022(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus022(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById023(@Param("id") Long id);

    List<BigEntity> listByStatus023(@Param("status") Integer status);

    BigEntity selectById024(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus024(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById025(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus025(BigEntity row);

    BigEntity selectById026(@Param("id") Long id);

    List<BigEntity> listByStatus026(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById027(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus027(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById028(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus028(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById029(@Param("id") Long id);

    List<BigEntity> listByStatus029(@Param("status") Integer status);

    BigEntity selectById030(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus030(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById031(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus031(BigEntity row);

    BigEntity selectById032(@Param("id") Long id);

    List<BigEntity> listByStatus032(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById033(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus033(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById034(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus034(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById035(@Param("id") Long id);

    List<BigEntity> listByStatus035(@Param("status") Integer status);

    BigEntity selectById036(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus036(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById037(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus037(BigEntity row);

    BigEntity selectById038(@Param("id") Long id);

    List<BigEntity> listByStatus038(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById039(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus039(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById040(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus040(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById041(@Param("id") Long id);

    List<BigEntity> listByStatus041(@Param("status") Integer status);

    BigEntity selectById042(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus042(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById043(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus043(BigEntity row);

    BigEntity selectById044(@Param("id") Long id);

    List<BigEntity> listByStatus044(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById045(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus045(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById046(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus046(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById047(@Param("id") Long id);

    List<BigEntity> listByStatus047(@Param("status") Integer status);

    BigEntity selectById048(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus048(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById049(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus049(BigEntity row);

    BigEntity selectById050(@Param("id") Long id);

    List<BigEntity> listByStatus050(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById051(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus051(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById052(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus052(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById053(@Param("id") Long id);

    List<BigEntity> listByStatus053(@Param("status") Integer status);

    BigEntity selectById054(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus054(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById055(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus055(BigEntity row);

    BigEntity selectById056(@Param("id") Long id);

    List<BigEntity> listByStatus056(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById057(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus057(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById058(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus058(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById059(@Param("id") Long id);

    List<BigEntity> listByStatus059(@Param("status") Integer status);

    BigEntity selectById060(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus060(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById061(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus061(BigEntity row);

    BigEntity selectById062(@Param("id") Long id);

    List<BigEntity> listByStatus062(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById063(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus063(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById064(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus064(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById065(@Param("id") Long id);

    List<BigEntity> listByStatus065(@Param("status") Integer status);

    BigEntity selectById066(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus066(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById067(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus067(BigEntity row);

    BigEntity selectById068(@Param("id") Long id);

    List<BigEntity> listByStatus068(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById069(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus069(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById070(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus070(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById071(@Param("id") Long id);

    List<BigEntity> listByStatus071(@Param("status") Integer status);

    BigEntity selectById072(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus072(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById073(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus073(BigEntity row);

    BigEntity selectById074(@Param("id") Long id);

    List<BigEntity> listByStatus074(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById075(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus075(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById076(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus076(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById077(@Param("id") Long id);

    List<BigEntity> listByStatus077(@Param("status") Integer status);

    BigEntity selectById078(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus078(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById079(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus079(BigEntity row);

    BigEntity selectById080(@Param("id") Long id);

    List<BigEntity> listByStatus080(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById081(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus081(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById082(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus082(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById083(@Param("id") Long id);

    List<BigEntity> listByStatus083(@Param("status") Integer status);

    BigEntity selectById084(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus084(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById085(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus085(BigEntity row);

    BigEntity selectById086(@Param("id") Long id);

    List<BigEntity> listByStatus086(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById087(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus087(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById088(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus088(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById089(@Param("id") Long id);

    List<BigEntity> listByStatus089(@Param("status") Integer status);

    BigEntity selectById090(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus090(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById091(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus091(BigEntity row);

    BigEntity selectById092(@Param("id") Long id);

    List<BigEntity> listByStatus092(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById093(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus093(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById094(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus094(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById095(@Param("id") Long id);

    List<BigEntity> listByStatus095(@Param("status") Integer status);

    BigEntity selectById096(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus096(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById097(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus097(BigEntity row);

    BigEntity selectById098(@Param("id") Long id);

    List<BigEntity> listByStatus098(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById099(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus099(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById100(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus100(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById101(@Param("id") Long id);

    List<BigEntity> listByStatus101(@Param("status") Integer status);

    BigEntity selectById102(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus102(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById103(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus103(BigEntity row);

    BigEntity selectById104(@Param("id") Long id);

    List<BigEntity> listByStatus104(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById105(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus105(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById106(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus106(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById107(@Param("id") Long id);

    List<BigEntity> listByStatus107(@Param("status") Integer status);

    BigEntity selectById108(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus108(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById109(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus109(BigEntity row);

    BigEntity selectById110(@Param("id") Long id);

    List<BigEntity> listByStatus110(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById111(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus111(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById112(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus112(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById113(@Param("id") Long id);

    List<BigEntity> listByStatus113(@Param("status") Integer status);

    BigEntity selectById114(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus114(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById115(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus115(BigEntity row);

    BigEntity selectById116(@Param("id") Long id);

    List<BigEntity> listByStatus116(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById117(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus117(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById118(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus118(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById119(@Param("id") Long id);

    List<BigEntity> listByStatus119(@Param("status") Integer status);

    BigEntity selectById120(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus120(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById121(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus121(BigEntity row);

    BigEntity selectById122(@Param("id") Long id);

    List<BigEntity> listByStatus122(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById123(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus123(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById124(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus124(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById125(@Param("id") Long id);

    List<BigEntity> listByStatus125(@Param("status") Integer status);

    BigEntity selectById126(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus126(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById127(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus127(BigEntity row);

    BigEntity selectById128(@Param("id") Long id);

    List<BigEntity> listByStatus128(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById129(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus129(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById130(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus130(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById131(@Param("id") Long id);

    List<BigEntity> listByStatus131(@Param("status") Integer status);

    BigEntity selectById132(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus132(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById133(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus133(BigEntity row);

    BigEntity selectById134(@Param("id") Long id);

    List<BigEntity> listByStatus134(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById135(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus135(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById136(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus136(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById137(@Param("id") Long id);

    List<BigEntity> listByStatus137(@Param("status") Integer status);

    BigEntity selectById138(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus138(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById139(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus139(BigEntity row);

    BigEntity selectById140(@Param("id") Long id);

    List<BigEntity> listByStatus140(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById141(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus141(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById142(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus142(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById143(@Param("id") Long id);

    List<BigEntity> listByStatus143(@Param("status") Integer status);

    BigEntity selectById144(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus144(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById145(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus145(BigEntity row);

    BigEntity selectById146(@Param("id") Long id);

    List<BigEntity> listByStatus146(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById147(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus147(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById148(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus148(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById149(@Param("id") Long id);

    List<BigEntity> listByStatus149(@Param("status") Integer status);

    BigEntity selectById150(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus150(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById151(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus151(BigEntity row);

    BigEntity selectById152(@Param("id") Long id);

    List<BigEntity> listByStatus152(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById153(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus153(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById154(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus154(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById155(@Param("id") Long id);

    List<BigEntity> listByStatus155(@Param("status") Integer status);

    BigEntity selectById156(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus156(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById157(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus157(BigEntity row);

    BigEntity selectById158(@Param("id") Long id);

    List<BigEntity> listByStatus158(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById159(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus159(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById160(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus160(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById161(@Param("id") Long id);

    List<BigEntity> listByStatus161(@Param("status") Integer status);

    BigEntity selectById162(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus162(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById163(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus163(BigEntity row);

    BigEntity selectById164(@Param("id") Long id);

    List<BigEntity> listByStatus164(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById165(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus165(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById166(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus166(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById167(@Param("id") Long id);

    List<BigEntity> listByStatus167(@Param("status") Integer status);

    BigEntity selectById168(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus168(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById169(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus169(BigEntity row);

    BigEntity selectById170(@Param("id") Long id);

    List<BigEntity> listByStatus170(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById171(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus171(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById172(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus172(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById173(@Param("id") Long id);

    List<BigEntity> listByStatus173(@Param("status") Integer status);

    BigEntity selectById174(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus174(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById175(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus175(BigEntity row);

    BigEntity selectById176(@Param("id") Long id);

    List<BigEntity> listByStatus176(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById177(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus177(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById178(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus178(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById179(@Param("id") Long id);

    List<BigEntity> listByStatus179(@Param("status") Integer status);

    BigEntity selectById180(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus180(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById181(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus181(BigEntity row);

    BigEntity selectById182(@Param("id") Long id);

    List<BigEntity> listByStatus182(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById183(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus183(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById184(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus184(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById185(@Param("id") Long id);

    List<BigEntity> listByStatus185(@Param("status") Integer status);

    BigEntity selectById186(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus186(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById187(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus187(BigEntity row);

    BigEntity selectById188(@Param("id") Long id);

    List<BigEntity> listByStatus188(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById189(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus189(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById190(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus190(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById191(@Param("id") Long id);

    List<BigEntity> listByStatus191(@Param("status") Integer status);

    BigEntity selectById192(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus192(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById193(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus193(BigEntity row);

    BigEntity selectById194(@Param("id") Long id);

    List<BigEntity> listByStatus194(@Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById195(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus195(@Param("id") Long id, @Param("status") Integer status);

    BigEntity selectById196(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus196(BigEntity row);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById197(@Param("id") Long id);

    List<BigEntity> listByStatus197(@Param("status") Integer status);

    BigEntity selectById198(@Param("id") Long id);

    @Update({
        "UPDATE big_entity SET status = #{status}, update_time = now()"
        + " WHERE id = #{id}"
    })
    int listByStatus198(@Param("id") Long id, @Param("status") Integer status);

    @Select({
        "SELECT id, tenant_code, amount, status, create_time"
        + " FROM big_entity WHERE id = #{id}"
    })
    BigEntity selectById199(@Param("id") Long id);

    @Insert({
        "INSERT INTO big_entity (tenant_code, amount, status, create_time)"
        + " VALUES (#{tenantCode}, #{amount}, #{status}, now())"
    })
    int listByStatus199(BigEntity row);

    BigEntity selectById200(@Param("id") Long id);

    List<BigEntity> listByStatus200(@Param("status") Integer status);

    @Delete("DELETE FROM big_entity WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    List<BigEntity> selectPage(@Param("tenantCode") String tenantCode,
                               @Param("offset") int offset,
                               @Param("limit") int limit);
}
