package com.xitong.music.pojo;

import java.io.Serializable;
import java.util.Date;

/**
 * 频谱选择日志
 */
public class SpectrumSelectionLog implements Serializable {
    private Integer id;
    private Integer consumerId;
    private Integer songId;
    private Integer spectrumType;
    private String spectrumName;
    private Date createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getConsumerId() {
        return consumerId;
    }

    public void setConsumerId(Integer consumerId) {
        this.consumerId = consumerId;
    }

    public Integer getSongId() {
        return songId;
    }

    public void setSongId(Integer songId) {
        this.songId = songId;
    }

    public Integer getSpectrumType() {
        return spectrumType;
    }

    public void setSpectrumType(Integer spectrumType) {
        this.spectrumType = spectrumType;
    }

    public String getSpectrumName() {
        return spectrumName;
    }

    public void setSpectrumName(String spectrumName) {
        this.spectrumName = spectrumName;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
