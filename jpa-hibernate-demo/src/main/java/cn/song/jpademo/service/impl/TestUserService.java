package cn.song.jpademo.service.impl;

import cn.hutool.core.map.MapUtil;
import cn.song.jpademo.core.CoreCurdService;
import cn.song.jpademo.entity.TestUserEntity;
import cn.song.jpademo.repository.TestUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;

@Service
public class TestUserService extends CoreCurdService<TestUserEntity, TestUserRepository> {

    public void findAll() {
        List<TestUserEntity> testUserEntities = findAllByParams();
        for (TestUserEntity testUserEntity : testUserEntities) {
            System.out.println(testUserEntity.getUsername());
        }
    }

    public void findAllByParam() {
        List<TestUserEntity> testUserEntities = findAllByParams(MapUtil.builder(new HashMap<String, Object>())
                .put("username_like", "wang")
                .build());
        for (TestUserEntity testUserEntity : testUserEntities) {
            System.out.println(testUserEntity.getUsername());
        }
    }

}
