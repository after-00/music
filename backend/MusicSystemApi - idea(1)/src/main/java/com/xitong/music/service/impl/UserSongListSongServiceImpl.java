package com.xitong.music.service.impl;

import com.xitong.music.dao.UserSongListSongMapper;
import com.xitong.music.pojo.Song;
import com.xitong.music.pojo.UserSongListSong;
import com.xitong.music.service.UserSongListSongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserSongListSongServiceImpl implements UserSongListSongService {

    @Autowired
    private UserSongListSongMapper userSongListSongMapper;

    @Override
    public boolean insert(UserSongListSong userSongListSong) {
        return userSongListSongMapper.insert(userSongListSong) > 0;
    }

    @Override
    public boolean deleteBySongListId(Integer songListId) {
        return userSongListSongMapper.deleteBySongListId(songListId) > 0;
    }

    @Override
    public boolean deleteBySongListIdAndSongId(Integer songListId, Integer songId) {
        return userSongListSongMapper.deleteBySongListIdAndSongId(songListId, songId) > 0;
    }

    @Override
    public boolean existSong(Integer songListId, Integer songId) {
        return userSongListSongMapper.existSong(songListId, songId) > 0;
    }

    @Override
    public List<Song> songDetailOfSongListId(Integer songListId) {
        return userSongListSongMapper.songDetailOfSongListId(songListId);
    }
}
