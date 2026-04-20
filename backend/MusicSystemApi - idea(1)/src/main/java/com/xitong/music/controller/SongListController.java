package com.xitong.music.controller;

import com.alibaba.fastjson.JSONObject;
import com.xitong.music.pojo.SongList;
import com.xitong.music.service.SongListService;
import com.xitong.music.utils.Consts;
import com.xitong.music.utils.PathUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;

/**
 * 歌单控制器
 */
@RestController
@RequestMapping("/songList")
@Api(tags = "歌单")
public class SongListController {

    private static final String DEFAULT_SONG_LIST_PIC = "/img/songListPic/169167160412501.jpg";

    @Autowired
    private SongListService songListService;

    /**
     * 添加歌单
     */
    @ApiOperation(value = "添加歌单")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Object addSongList(HttpServletRequest request,
                              @RequestParam(value = "file", required = false) MultipartFile picFile) {
        JSONObject jsonObject = new JSONObject();
        try {
            String title = getTrimmedParam(request, "title");
            String pic = getTrimmedParam(request, "pic");
            String introduction = getTrimmedParam(request, "introduction");
            String style = getTrimmedParam(request, "style");

            SongList songList = new SongList();
            songList.setTitle(title);
            songList.setPic(resolveSongListPic(picFile, pic));
            songList.setIntroduction(introduction);
            songList.setStyle(style);

            boolean flag = songListService.insert(songList);
            if (flag) {
                jsonObject.put(Consts.CODE, 1);
                jsonObject.put(Consts.MSG, "添加成功");
                return jsonObject;
            }
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "添加失败");
            return jsonObject;
        } catch (Exception e) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "添加失败");
            return jsonObject;
        }
    }

    /**
     * 修改歌单
     */
    @ApiOperation(value = "修改歌单")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Object updateSongList(HttpServletRequest request,
                                 @RequestParam(value = "file", required = false) MultipartFile picFile) {
        JSONObject jsonObject = new JSONObject();
        try {
            String id = getTrimmedParam(request, "id");
            String title = getTrimmedParam(request, "title");
            String introduction = getTrimmedParam(request, "introduction");
            String style = getTrimmedParam(request, "style");
            String pic = getTrimmedParam(request, "pic");

            SongList songList = new SongList();
            songList.setId(Integer.parseInt(id));
            songList.setTitle(title);
            songList.setIntroduction(introduction);
            songList.setStyle(style);

            String resolvedPic = resolveSongListPic(picFile, pic);
            if (!resolvedPic.isEmpty()) {
                songList.setPic(resolvedPic);
            }

            boolean flag = songListService.update(songList);
            if (flag) {
                jsonObject.put(Consts.CODE, 1);
                jsonObject.put(Consts.MSG, "修改成功");
                return jsonObject;
            }
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "修改失败");
            return jsonObject;
        } catch (Exception e) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "修改失败");
            return jsonObject;
        }
    }

    /**
     * 删除歌单
     */
    @ApiOperation(value = "删除歌单")
    @RequestMapping(value = "/delete", method = RequestMethod.GET)
    public Object deleteSongList(HttpServletRequest request) {
        String id = request.getParameter("id").trim();
        return songListService.delete(Integer.parseInt(id));
    }

    /**
     * 根据主键查询整个对象
     */
    @ApiOperation(value = "根据主键查询整个对象")
    @RequestMapping(value = "/selectByPrimaryKey", method = RequestMethod.GET)
    public Object selectByPrimaryKey(HttpServletRequest request) {
        String id = request.getParameter("id").trim();
        return songListService.selectByPrimaryKey(Integer.parseInt(id));
    }

    /**
     * 查询所有歌单
     */
    @ApiOperation(value = "查询所有歌单")
    @RequestMapping(value = "/allSongList", method = RequestMethod.GET)
    public Object allSongList(HttpServletRequest request) {
        return songListService.allSongList();
    }

    /**
     * 根据标题精确查询歌单列表
     */
    @ApiOperation(value = "根据标题精确查询歌单列表")
    @RequestMapping(value = "/songListOfTitle", method = RequestMethod.GET)
    public Object songListOfName(HttpServletRequest request) {
        String title = request.getParameter("title").trim();
        return songListService.songListOfTitle(title);
    }

    /**
     * 根据标题模糊查询歌单列表
     */
    @ApiOperation(value = "根据标题模糊查询歌单列表")
    @RequestMapping(value = "/likeTitle", method = RequestMethod.GET)
    public Object likeTitle(HttpServletRequest request) {
        String title = request.getParameter("title").trim();
        return songListService.likeTitle("%" + title + "%");
    }

    /**
     * 根据风格模糊查询歌单列表
     */
    @ApiOperation(value = "根据风格模糊查询歌单列表")
    @RequestMapping(value = "/likeStyle", method = RequestMethod.GET)
    public Object likeStyle(HttpServletRequest request) {
        String style = request.getParameter("style").trim();
        return songListService.likeStyle("%" + style + "%");
    }

    /**
     * 更新歌单图片
     */
    @ApiOperation(value = "更新歌单图片")
    @RequestMapping(value = "/updateSongListPic", method = RequestMethod.POST)
    public Object updateSongListPic(@RequestParam("file") MultipartFile avatorFile,
                                    @RequestParam("id") int id) {
        JSONObject jsonObject = new JSONObject();
        if (avatorFile.isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "文件上传失败");
            return jsonObject;
        }
        try {
            String storeAvatorPath = saveSongListPic(avatorFile);
            SongList songList = new SongList();
            songList.setId(id);
            songList.setPic(storeAvatorPath);
            boolean flag = songListService.update(songList);
            if (flag) {
                jsonObject.put(Consts.CODE, 1);
                jsonObject.put(Consts.MSG, "上传成功");
                jsonObject.put("pic", storeAvatorPath);
                return jsonObject;
            }
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "上传失败");
            return jsonObject;
        } catch (IOException e) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "上传失败" + e.getMessage());
            return jsonObject;
        }
    }

    private String getTrimmedParam(HttpServletRequest request, String key) {
        String value = request.getParameter(key);
        return value == null ? "" : value.trim();
    }

    private String resolveSongListPic(MultipartFile picFile, String currentPic) throws IOException {
        if (picFile == null || picFile.isEmpty()) {
            return currentPic.isEmpty() ? DEFAULT_SONG_LIST_PIC : currentPic;
        }
        return saveSongListPic(picFile);
    }

    private String saveSongListPic(MultipartFile picFile) throws IOException {
        String fileName = System.currentTimeMillis() + picFile.getOriginalFilename();
        String filePath = PathUtils.getClassLoadRootPath() + "/img/songListPic/";
        File folder = new File(filePath);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        File dest = new File(filePath + fileName);
        picFile.transferTo(dest);
        return "/img/songListPic/" + fileName;
    }
}
