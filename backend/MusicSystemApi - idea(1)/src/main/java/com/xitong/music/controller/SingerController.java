package com.xitong.music.controller;

import com.alibaba.fastjson.JSONObject;
import com.xitong.music.pojo.Singer;
import com.xitong.music.service.SingerService;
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
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 歌手控制器
 */
@RestController
@RequestMapping("/singer")
@Api(tags = "歌手")
public class SingerController {

    private static final String DEFAULT_SINGER_PIC = "/img/singerPic/1691472337467logo3.jpg";

    @Autowired
    private SingerService singerService;

    /**
     * 添加歌手
     */
    @ApiOperation(value = "添加歌手")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Object addSinger(HttpServletRequest request,
                            @RequestParam(value = "file", required = false) MultipartFile picFile) {
        JSONObject jsonObject = new JSONObject();
        try {
            String name = getTrimmedParam(request, "name");
            String sex = getTrimmedParam(request, "sex");
            String pic = getTrimmedParam(request, "pic");
            String birth = getTrimmedParam(request, "birth");
            String location = getTrimmedParam(request, "location");
            String introduction = getTrimmedParam(request, "introduction");

            Singer singer = new Singer();
            singer.setName(name);
            singer.setSex(Byte.valueOf(sex));
            singer.setPic(resolveSingerPic(picFile, pic));
            singer.setBirth(parseDate(birth));
            singer.setLocation(location);
            singer.setIntroduction(introduction);

            boolean flag = singerService.insert(singer);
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
     * 修改歌手
     */
    @ApiOperation(value = "修改歌手")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Object updateSinger(HttpServletRequest request,
                               @RequestParam(value = "file", required = false) MultipartFile picFile) {
        JSONObject jsonObject = new JSONObject();
        try {
            String id = getTrimmedParam(request, "id");
            String name = getTrimmedParam(request, "name");
            String sex = getTrimmedParam(request, "sex");
            String birth = getTrimmedParam(request, "birth");
            String location = getTrimmedParam(request, "location");
            String introduction = getTrimmedParam(request, "introduction");
            String pic = getTrimmedParam(request, "pic");

            Singer singer = new Singer();
            singer.setId(Integer.parseInt(id));
            singer.setName(name);
            singer.setSex(Byte.valueOf(sex));
            singer.setBirth(parseDate(birth));
            singer.setLocation(location);
            singer.setIntroduction(introduction);

            String resolvedPic = resolveSingerPic(picFile, pic);
            if (!resolvedPic.isEmpty()) {
                singer.setPic(resolvedPic);
            }

            boolean flag = singerService.update(singer);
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
     * 删除歌手
     */
    @ApiOperation(value = "删除歌手")
    @RequestMapping(value = "/delete", method = RequestMethod.GET)
    public Object deleteSinger(HttpServletRequest request) {
        String id = request.getParameter("id").trim();
        return singerService.delete(Integer.parseInt(id));
    }

    /**
     * 根据主键查询整个对象
     */
    @ApiOperation(value = "根据主键查询整个对象")
    @RequestMapping(value = "/selectByPrimaryKey", method = RequestMethod.GET)
    public Object selectByPrimaryKey(HttpServletRequest request) {
        String id = request.getParameter("id").trim();
        return singerService.selectByPrimaryKey(Integer.parseInt(id));
    }

    /**
     * 查询所有歌手
     */
    @ApiOperation(value = "查询所有歌手")
    @RequestMapping(value = "/allSinger", method = RequestMethod.GET)
    public Object allSinger(HttpServletRequest request) {
        return singerService.allSinger();
    }

    /**
     * 根据歌手名字模糊查询列表
     */
    @ApiOperation(value = "根据歌手名字模糊查询列表")
    @RequestMapping(value = "/singerOfName", method = RequestMethod.GET)
    public Object singerOfName(HttpServletRequest request) {
        String name = request.getParameter("name").trim();
        return singerService.singerOfName("%" + name + "%");
    }

    /**
     * 根据性别查询
     */
    @ApiOperation(value = "根据性别查询")
    @RequestMapping(value = "/singerOfSex", method = RequestMethod.GET)
    public Object singerOfSex(HttpServletRequest request) {
        String sex = request.getParameter("sex").trim();
        return singerService.singerOfSex(Integer.parseInt(sex));
    }

    /**
     * 更新歌手图片
     */
    @ApiOperation(value = "更新歌手图片")
    @RequestMapping(value = "/updateSingerPic", method = RequestMethod.POST)
    public Object updateSingerPic(@RequestParam("file") MultipartFile avatorFile,
                                  @RequestParam("id") int id) {
        JSONObject jsonObject = new JSONObject();
        if (avatorFile.isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "文件上传失败");
            return jsonObject;
        }
        try {
            String storeAvatorPath = saveSingerPic(avatorFile);
            Singer singer = new Singer();
            singer.setId(id);
            singer.setPic(storeAvatorPath);
            boolean flag = singerService.update(singer);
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

    private Date parseDate(String birth) throws ParseException {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.parse(birth);
    }

    private String resolveSingerPic(MultipartFile picFile, String currentPic) throws IOException {
        if (picFile == null || picFile.isEmpty()) {
            return currentPic.isEmpty() ? DEFAULT_SINGER_PIC : currentPic;
        }
        return saveSingerPic(picFile);
    }

    private String saveSingerPic(MultipartFile picFile) throws IOException {
        String fileName = System.currentTimeMillis() + picFile.getOriginalFilename();
        String filePath = PathUtils.getClassLoadRootPath() + "/img/singerPic/";
        File folder = new File(filePath);
        if (!folder.exists()) {
            folder.mkdirs();
        }
        File dest = new File(filePath + fileName);
        picFile.transferTo(dest);
        return "/img/singerPic/" + fileName;
    }
}
