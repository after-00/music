package com.xitong.music.service.impl;

import com.xitong.music.dao.UserSongListMapper;
import com.xitong.music.pojo.UserSongList;
import com.xitong.music.service.UserSongListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserSongListServiceImpl implements UserSongListService {

    @Autowired
    private UserSongListMapper userSongListMapper;

    @Override
    public boolean insert(UserSongList userSongList) {
        return userSongListMapper.insert(userSongList) > 0;
    }

    @Override
    public boolean deleteByIdAndUserId(Integer id, Integer userId) {
        return userSongListMapper.deleteByIdAndUserId(id, userId) > 0;
    }

    @Override
    public List<UserSongList> userSongListOfUserId(Integer userId) {
        return userSongListMapper.userSongListOfUserId(userId);
    }

    @Override
    public boolean existTitle(Integer userId, String title) {
        return userSongListMapper.existTitle(userId, title) > 0;
    }

    @Override
    public boolean existByIdAndUserId(Integer id, Integer userId) {
        return userSongListMapper.existByIdAndUserId(id, userId) > 0;
    }
}
