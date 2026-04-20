package com.xitong.music.dao;

import com.xitong.music.pojo.UserSongList;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSongListMapper {

    int insert(UserSongList userSongList);

    int deleteByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);

    List<UserSongList> userSongListOfUserId(Integer userId);

    int existTitle(@Param("userId") Integer userId, @Param("title") String title);

    int existByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);
}
