package com.xitong.music.service.impl;

import com.xitong.music.dao.AdminMapper;
import com.xitong.music.pojo.Admin;
import com.xitong.music.service.AdminService;
import com.xitong.music.utils.PasswordUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 绠＄悊鍛榮ervice瀹炵幇绫?
 */
@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;

    /**
     * 楠岃瘉瀵嗙爜鏄惁姝ｇ‘
     *
     * @param username
     * @param password
     */
    @Override
    public boolean verifyPassword(String username, String password) {
        Admin admin = adminMapper.getByName(username);
        return admin != null && PasswordUtils.matches(password, admin.getPassword());
    }
}
