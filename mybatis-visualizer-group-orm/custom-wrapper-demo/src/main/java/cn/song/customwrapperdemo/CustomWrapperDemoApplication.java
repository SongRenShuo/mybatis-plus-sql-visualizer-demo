package cn.song.customwrapperdemo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 自研 Wrapper 分层 + Service 封装复现宿主（D256）。
 *
 * <p>独立模块，端口 8083；数据源复用 mpj_demo 库（表由 mybatis-plus-join-demo 的
 * db/schema.sql 初始化）。端点见 {@code DeviceJoinController}。</p>
 *
 * @author SongRenShuo
 */
@SpringBootApplication
@MapperScan("cn.song.customwrapperdemo.mapper")
public class CustomWrapperDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomWrapperDemoApplication.class, args);
    }
}