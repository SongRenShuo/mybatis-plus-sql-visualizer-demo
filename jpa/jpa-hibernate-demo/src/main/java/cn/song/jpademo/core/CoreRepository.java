package cn.song.jpademo.core;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface CoreRepository<T extends EntityTemplate> extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
}