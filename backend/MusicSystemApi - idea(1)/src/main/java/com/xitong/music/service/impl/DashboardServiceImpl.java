package com.xitong.music.service.impl;

import com.xitong.music.dao.DashboardMapper;
import com.xitong.music.pojo.SpectrumSelectionLog;
import com.xitong.music.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {
    @Autowired
    private DashboardMapper dashboardMapper;

    @Override
    public Map<String, Object> dashboardDistribution() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("consumerCount", dashboardMapper.consumerCount());
        overview.put("songCount", dashboardMapper.songCount());
        overview.put("singerCount", dashboardMapper.singerCount());
        overview.put("songListCount", dashboardMapper.songListCount());

        Map<String, Object> result = new HashMap<>();
        result.put("overview", overview);
        result.put("songCategoryDistribution", dashboardMapper.songCategoryDistribution());
        result.put("singerGenderDistribution", dashboardMapper.singerGenderDistribution());
        result.put("spectrumSelectionDistribution", dashboardMapper.spectrumSelectionDistribution());
        return result;
    }

    @Override
    public boolean insertSpectrumSelection(SpectrumSelectionLog spectrumSelectionLog) {
        return dashboardMapper.insertSpectrumSelection(spectrumSelectionLog) > 0;
    }
}
