package com.xitong.music.controller;

import com.alibaba.fastjson.JSONObject;
import com.xitong.music.pojo.UserSongList;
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
@RequestMapping("/userSongList")
@Api(tags = "用户歌单")
public class UserSongListController {

    @Autowired
    private UserSongListService userSongListService;

    @Autowired
    private UserSongListSongService userSongListSongService;

    @ApiOperation(value = "创建用户歌单")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Object addUserSongList(HttpServletRequest request) {
        JSONObject jsonObject = new JSONObject();
        String userId = getTrimmedParam(request, "userId");
        String title = getTrimmedParam(request, "title");
        if (userId.isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "用户不能为空");
            return jsonObject;
        }
        if (title.isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "歌单名称不能为空");
            return jsonObject;
        }
        Integer parsedUserId = Integer.parseInt(userId);
        if (userSongListService.existTitle(parsedUserId, title)) {
            jsonObject.put(Consts.CODE, 2);
            jsonObject.put(Consts.MSG, "歌单已存在");
            return jsonObject;
        }

        UserSongList userSongList = new UserSongList();
        userSongList.setUserId(parsedUserId);
        userSongList.setTitle(title);
        boolean flag = userSongListService.insert(userSongList);
        if (flag) {
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "创建成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "创建失败");
        return jsonObject;
    }

    @ApiOperation(value = "删除用户歌单")
    @RequestMapping(value = "/delete", method = RequestMethod.GET)
    public Object deleteUserSongList(HttpServletRequest request) {
        JSONObject jsonObject = new JSONObject();
        String id = getTrimmedParam(request, "id");
        String userId = getTrimmedParam(request, "userId");
        if (id.isEmpty() || userId.isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "参数不能为空");
            return jsonObject;
        }
        Integer songListId = Integer.parseInt(id);
        Integer parsedUserId = Integer.parseInt(userId);
        if (!userSongListService.existByIdAndUserId(songListId, parsedUserId)) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "歌单不存在");
            return jsonObject;
        }
        boolean flag = userSongListService.deleteByIdAndUserId(songListId, parsedUserId);
        if (flag) {
            userSongListSongService.deleteBySongListId(songListId);
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "删除成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "删除失败");
        return jsonObject;
    }

    @ApiOperation(value = "查询用户歌单")
    @RequestMapping(value = "/detail", method = RequestMethod.GET)
    public Object detail(HttpServletRequest request) {
        String userId = getTrimmedParam(request, "userId");
        return userSongListService.userSongListOfUserId(Integer.parseInt(userId));
    }

    private String getTrimmedParam(HttpServletRequest request, String key) {
        String value = request.getParameter(key);
        return value == null ? "" : value.trim();
    }
}
