package cn.song.jpademo.repository;

import cn.song.jpademo.core.CoreRepository;
import cn.song.jpademo.entity.CustomerEntity;
import cn.song.jpademo.entity.TestUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TestUserRepository extends CoreRepository<TestUserEntity> {

}
