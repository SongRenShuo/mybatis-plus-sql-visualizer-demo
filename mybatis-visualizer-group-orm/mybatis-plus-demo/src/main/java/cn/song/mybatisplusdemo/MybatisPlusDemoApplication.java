package cn.song.mybatisplusdemo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * MyBatis-Plus Demo 启动类
 *
 * @author SongRenShuo
 */
@EnableScheduling
@SpringBootApplication
@MapperScan({"cn.song.mybatisplusdemo.mapper", "cn.song.mybatisplusdemo.accept"})
public class MybatisPlusDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MybatisPlusDemoApplication.class, args);
    }
}
