package com.xitong.music.pojo;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户歌单中的歌曲关系
 */
public class UserSongListSong implements Serializable {

    private Integer id;

    private Integer songListId;

    private Integer songId;

    private Date createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSongListId() {
        return songListId;
    }

    public void setSongListId(Integer songListId) {
        this.songListId = songListId;
    }

    public Integer getSongId() {
        return songId;
    }

    public void setSongId(Integer songId) {
        this.songId = songId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "UserSongListSong{" +
                "id=" + id +
                ", songListId=" + songListId +
                ", songId=" + songId +
                ", createTime=" + createTime +
                '}';
    }
}
