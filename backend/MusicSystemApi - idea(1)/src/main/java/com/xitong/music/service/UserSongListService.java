package com.xitong.music.service;

import com.xitong.music.pojo.UserSongList;

import java.util.List;

public interface UserSongListService {

    boolean insert(UserSongList userSongList);

    boolean deleteByIdAndUserId(Integer id, Integer userId);

    List<UserSongList> userSongListOfUserId(Integer userId);

    boolean existTitle(Integer userId, String title);

    boolean existByIdAndUserId(Integer id, Integer userId);
}
