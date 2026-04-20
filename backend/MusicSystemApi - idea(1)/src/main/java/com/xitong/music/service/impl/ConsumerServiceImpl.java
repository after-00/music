package com.xitong.music.service.impl;

import com.xitong.music.dao.ConsumerMapper;
import com.xitong.music.pojo.Consumer;
import com.xitong.music.service.ConsumerService;
import com.xitong.music.utils.PasswordUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 前端用户service实现类
 */
@Service
public class ConsumerServiceImpl implements ConsumerService {

    @Autowired
    private ConsumerMapper consumerMapper;

    /**
     * 增加
     *
     * @param consumer
     */
    @Override
    public boolean insert(Consumer consumer) {
        if (consumer.getPassword() != null) {
            consumer.setPassword(PasswordUtils.hash(consumer.getPassword()));
        }
        return consumerMapper.insert(consumer)>0;
    }

    /**
     * 修改
     *
     * @param consumer
     */
    @Override
    public boolean update(Consumer consumer) {
        if (consumer.getPassword() != null) {
            consumer.setPassword(PasswordUtils.hash(consumer.getPassword()));
        }
        return consumerMapper.update(consumer)>0;
    }

    /**
     * 删除
     *
     * @param id
     */
    @Override
    public boolean delete(Integer id) {
        return consumerMapper.delete(id)>0;
    }

    /**
     * 根据主键查询整个对象
     *
     * @param id
     */
    @Override
    public Consumer selectByPrimaryKey(Integer id) {
        return consumerMapper.selectByPrimaryKey(id);
    }

    /**
     * 查询所有用户
     */
    @Override
    public List<Consumer> allConsumer() {
        return consumerMapper.allConsumer();
    }

    /**
     * 查看密码是否正确
     *
     * @param username
     * @param password
     */
    @Override
    public boolean verifyPassword(String username, String password) {
        Consumer consumer = consumerMapper.getByUsername(username);
        if (consumer == null || consumer.getPassword() == null) {
            return false;
        }
        boolean matches = PasswordUtils.matches(password, consumer.getPassword());
        if (matches && PasswordUtils.needsHashing(consumer.getPassword())) {
            Consumer updateConsumer = new Consumer();
            updateConsumer.setId(consumer.getId());
            updateConsumer.setPassword(PasswordUtils.hash(password));
            consumerMapper.update(updateConsumer);
        }
        return matches;
    }

    /**
     * 根据账号查询
     *
     * @param username
     */
    @Override
    public Consumer getByUsername(String username) {
        return consumerMapper.getByUsername(username);
    }
}
