package com.xitong.music.service;

import com.xitong.music.pojo.Song;
import com.xitong.music.pojo.UserSongListSong;

import java.util.List;

public interface UserSongListSongService {

    boolean insert(UserSongListSong userSongListSong);

    boolean deleteBySongListId(Integer songListId);

    boolean deleteBySongListIdAndSongId(Integer songListId, Integer songId);

    boolean existSong(Integer songListId, Integer songId);

    List<Song> songDetailOfSongListId(Integer songListId);
}
