package com.xitong.music.dao;

import com.xitong.music.pojo.SpectrumSelectionLog;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface DashboardMapper {
    int consumerCount();

    int songCount();

    int singerCount();

    int songListCount();

    List<Map<String, Object>> songCategoryDistribution();

    List<Map<String, Object>> singerGenderDistribution();

    List<Map<String, Object>> spectrumSelectionDistribution();

    int insertSpectrumSelection(SpectrumSelectionLog spectrumSelectionLog);
}
