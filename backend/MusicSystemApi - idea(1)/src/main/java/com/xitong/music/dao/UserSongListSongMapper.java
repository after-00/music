package com.xitong.music.dao;

import com.xitong.music.pojo.Song;
import com.xitong.music.pojo.UserSongListSong;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSongListSongMapper {

    int insert(UserSongListSong userSongListSong);

    int deleteBySongListId(Integer songListId);

    int deleteBySongListIdAndSongId(@Param("songListId") Integer songListId, @Param("songId") Integer songId);

    int existSong(@Param("songListId") Integer songListId, @Param("songId") Integer songId);

    List<Song> songDetailOfSongListId(Integer songListId);
}
