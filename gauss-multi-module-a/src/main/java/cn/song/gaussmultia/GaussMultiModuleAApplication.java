package cn.song.gaussmultia;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Gauss 双模块并行捕获复验 - 模块 A 启动类。 */
@SpringBootApplication
@MapperScan("cn.song.gaussmultia.mapper")
public class GaussMultiModuleAApplication {

    public static void main(String[] args) {
        SpringApplication.run(GaussMultiModuleAApplication.class, args);
    }
}
