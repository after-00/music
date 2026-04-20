package com.xitong.music.controller;

import com.alibaba.fastjson.JSONObject;
import com.xitong.music.pojo.SpectrumSelectionLog;
import com.xitong.music.service.DashboardService;
import com.xitong.music.utils.Consts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @RequestMapping(value = "/distribution", method = RequestMethod.GET)
    public Object distribution() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(Consts.CODE, 1);
        jsonObject.put(Consts.MSG, "查询成功");

        JSONObject data = new JSONObject();
        data.putAll(dashboardService.dashboardDistribution());
        data.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        jsonObject.put("data", data);
        return jsonObject;
    }

    @RequestMapping(value = "/spectrum/select", method = RequestMethod.POST)
    public Object saveSpectrumSelection(HttpServletRequest request) {
        JSONObject jsonObject = new JSONObject();
        Integer spectrumType = parseInteger(request.getParameter("spectrumType"));
        if (spectrumType == null) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "频谱类型不能为空");
            return jsonObject;
        }

        SpectrumSelectionLog spectrumSelectionLog = new SpectrumSelectionLog();
        spectrumSelectionLog.setSpectrumType(spectrumType);
        spectrumSelectionLog.setSpectrumName(request.getParameter("spectrumName"));
        spectrumSelectionLog.setSongId(parseInteger(request.getParameter("songId")));
        spectrumSelectionLog.setConsumerId(parseInteger(request.getParameter("consumerId")));

        boolean flag = dashboardService.insertSpectrumSelection(spectrumSelectionLog);
        jsonObject.put(Consts.CODE, flag ? 1 : 0);
        jsonObject.put(Consts.MSG, flag ? "记录成功" : "记录失败");
        return jsonObject;
    }

    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
