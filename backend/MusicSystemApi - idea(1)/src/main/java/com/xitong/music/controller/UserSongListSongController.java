package com.xitong.music.controller;

import com.alibaba.fastjson.JSONObject;
import com.xitong.music.pojo.UserSongListSong;
import com.xitong.music.service.UserSongListService;
import com.xitong.music.service.UserSongListSongService;
import com.xitong.music.utils.Consts;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/userSongListSong")
@Api(tags = "用户歌单歌曲")
public class UserSongListSongController {

    @Autowired
    private UserSongListSongService userSongListSongService;

    @Autowired
    private UserSongListService userSongListService;

    @ApiOperation(value = "向用户歌单添加歌曲")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Object addSong(HttpServletRequest request) {
        JSONObject jsonObject = new JSONObject();
        String userId = getTrimmedParam(request, "userId");
        String songListId = getTrimmedParam(request, "songListId");
        String songId = getTrimmedParam(request, "songId");
        if (userId.isEmpty() || songListId.isEmpty() || songId.isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "参数不能为空");
            return jsonObject;
        }
        Integer parsedUserId = Integer.parseInt(userId);
        Integer parsedSongListId = Integer.parseInt(songListId);
        Integer parsedSongId = Integer.parseInt(songId);
        if (!userSongListService.existByIdAndUserId(parsedSongListId, parsedUserId)) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "歌单不存在");
            return jsonObject;
        }
        if (userSongListSongService.existSong(parsedSongListId, parsedSongId)) {
            jsonObject.put(Consts.CODE, 2);
            jsonObject.put(Consts.MSG, "歌曲已在歌单中");
            return jsonObject;
        }

        UserSongListSong userSongListSong = new UserSongListSong();
        userSongListSong.setSongListId(parsedSongListId);
        userSongListSong.setSongId(parsedSongId);
        boolean flag = userSongListSongService.insert(userSongListSong);
        if (flag) {
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "添加成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "添加失败");
        return jsonObject;
    }

    @ApiOperation(value = "查询用户歌单中的歌曲")
    @RequestMapping(value = "/detail", method = RequestMethod.GET)
    public Object detail(HttpServletRequest request) {
        String songListId = getTrimmedParam(request, "songListId");
        return userSongListSongService.songDetailOfSongListId(Integer.parseInt(songListId));
    }

    private String getTrimmedParam(HttpServletRequest request, String key) {
        String value = request.getParameter(key);
        return value == null ? "" : value.trim();
    }
}
