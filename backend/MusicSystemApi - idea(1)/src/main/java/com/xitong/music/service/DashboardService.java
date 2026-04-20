package com.xitong.music.service;

import com.xitong.music.pojo.SpectrumSelectionLog;

import java.util.Map;

public interface DashboardService {
    Map<String, Object> dashboardDistribution();

    boolean insertSpectrumSelection(SpectrumSelectionLog spectrumSelectionLog);
}
