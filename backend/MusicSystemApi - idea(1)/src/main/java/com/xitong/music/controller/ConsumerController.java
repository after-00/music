package com.xitong.music.controller;

import com.alibaba.fastjson.JSONObject;
import com.xitong.music.pojo.Consumer;
import com.xitong.music.service.ConsumerService;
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
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/consumer")
@Api(tags = "consumer")
public class ConsumerController {

    @Autowired
    private ConsumerService consumerService;

    @ApiOperation(value = "add consumer")
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Object addConsumer(HttpServletRequest request, HttpSession session) {
        JSONObject jsonObject = new JSONObject();
        String username = getTrimmedParameter(request, "username");
        String password = getTrimmedParameter(request, "password");
        String sex = getTrimmedParameter(request, "sex");
        String phoneNum = getTrimmedParameter(request, "phoneNum");
        String email = getTrimmedParameter(request, "email");
        String birth = getTrimmedParameter(request, "birth");
        String introduction = getTrimmedParameter(request, "introduction");
        String location = getTrimmedParameter(request, "location");
        String avator = getTrimmedParameter(request, "avator");
        String role = getTrimmedParameter(request, "role");

        if (username == null || username.equals("")) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "用户名不能为空");
            return jsonObject;
        }

        Consumer existedConsumer = consumerService.getByUsername(username);
        if (existedConsumer != null) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "用户名已存在");
            return jsonObject;
        }

        if (password == null || password.equals("")) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "密码不能为空");
            return jsonObject;
        }

        int requestedRole = parseRole(role);
        if (requestedRole != 0 && !isCurrentUserAdmin(session)) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "无权创建管理员账号");
            return jsonObject;
        }

        Consumer consumer = new Consumer();
        consumer.setUsername(username);
        consumer.setPassword(password);
        if (sex != null && !sex.equals("")) {
            consumer.setSex(new Byte(sex));
        }
        consumer.setPhoneNum(phoneNum);
        consumer.setEmail(email);
        consumer.setBirth(parseBirth(birth));
        consumer.setIntroduction(introduction);
        consumer.setLocation(location);
        consumer.setAvator(avator);
        consumer.setRole(requestedRole);
        boolean flag = consumerService.insert(consumer);
        if (flag) {
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "添加成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "添加失败");
        return jsonObject;
    }

    @ApiOperation(value = "update consumer")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Object updateConsumer(HttpServletRequest request, HttpSession session) {
        JSONObject jsonObject = new JSONObject();
        String id = getTrimmedParameter(request, "id");
        String username = getTrimmedParameter(request, "username");
        String password = getTrimmedParameter(request, "password");
        String sex = getTrimmedParameter(request, "sex");
        String phoneNum = getTrimmedParameter(request, "phoneNum");
        String email = getTrimmedParameter(request, "email");
        String birth = getTrimmedParameter(request, "birth");
        String introduction = getTrimmedParameter(request, "introduction");
        String location = getTrimmedParameter(request, "location");
        String role = getTrimmedParameter(request, "role");

        if (id == null || id.equals("")) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "用户ID不能为空");
            return jsonObject;
        }
        if (username == null || username.equals("")) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "用户名不能为空");
            return jsonObject;
        }

        Consumer consumer = new Consumer();
        consumer.setId(Integer.parseInt(id));
        consumer.setUsername(username);
        if (password != null && !password.equals("")) {
            consumer.setPassword(password);
        }
        if (sex != null && !sex.equals("")) {
            consumer.setSex(new Byte(sex));
        }
        consumer.setPhoneNum(phoneNum);
        consumer.setEmail(email);
        Date birthDate = parseBirth(birth);
        if (birthDate != null) {
            consumer.setBirth(birthDate);
        }
        consumer.setIntroduction(introduction);
        consumer.setLocation(location);
        if (role != null && !role.equals("")) {
            if (!isCurrentUserAdmin(session)) {
                jsonObject.put(Consts.CODE, 0);
                jsonObject.put(Consts.MSG, "无权修改用户角色");
                return jsonObject;
            }
            consumer.setRole(Integer.parseInt(role));
        }
        boolean flag = consumerService.update(consumer);
        if (flag) {
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "修改成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "修改失败");
        return jsonObject;
    }

    @ApiOperation(value = "delete consumer")
    @RequestMapping(value = "/delete", method = RequestMethod.GET)
    public Object deleteConsumer(HttpServletRequest request) {
        String id = getTrimmedParameter(request, "id");
        return consumerService.delete(Integer.parseInt(id));
    }

    @ApiOperation(value = "consumer detail")
    @RequestMapping(value = "/selectByPrimaryKey", method = RequestMethod.GET)
    public Object selectByPrimaryKey(HttpServletRequest request) {
        String id = getTrimmedParameter(request, "id");
        return sanitizeConsumer(consumerService.selectByPrimaryKey(Integer.parseInt(id)));
    }

    @ApiOperation(value = "all consumers")
    @RequestMapping(value = "/allConsumer", method = RequestMethod.GET)
    public Object allConsumer(HttpServletRequest request) {
        return sanitizeConsumers(consumerService.allConsumer());
    }

    @ApiOperation(value = "update consumer avatar")
    @RequestMapping(value = "/updateConsumerPic", method = RequestMethod.POST)
    public Object updateConsumerPic(@RequestParam("file") MultipartFile avatorFile,
                                    @RequestParam("id") int id) {
        JSONObject jsonObject = new JSONObject();
        if (avatorFile.isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "文件上传失败");
            return jsonObject;
        }
        String fileName = System.currentTimeMillis() + avatorFile.getOriginalFilename();
        String filePath = PathUtils.getClassLoadRootPath() + "/userImages/";
        File file1 = new File(filePath);
        if (!file1.exists()) {
            file1.mkdir();
        }
        File dest = new File(filePath + fileName);
        String storeAvatorPath = "/userImages/" + fileName;
        try {
            avatorFile.transferTo(dest);
            Consumer consumer = new Consumer();
            consumer.setId(id);
            consumer.setAvator(storeAvatorPath);
            boolean flag = consumerService.update(consumer);
            if (flag) {
                jsonObject.put(Consts.CODE, 1);
                jsonObject.put(Consts.MSG, "上传成功");
                jsonObject.put("avator", storeAvatorPath);
                return jsonObject;
            }
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "上传失败");
            return jsonObject;
        } catch (IOException e) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "上传失败" + e.getMessage());
        } finally {
            return jsonObject;
        }
    }

    @ApiOperation(value = "consumer login")
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public Object login(HttpServletRequest request, HttpSession session) {
        JSONObject jsonObject = new JSONObject();
        String username = getTrimmedParameter(request, "username");
        String password = getTrimmedParameter(request, "password");
        if (username == null || username.equals("")) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "用户名不能为空");
            return jsonObject;
        }
        if (password == null || password.equals("")) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "密码不能为空");
            return jsonObject;
        }

        boolean flag = consumerService.verifyPassword(username, password);
        if (flag) {
            session.setAttribute(Consts.NAME, username);
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "登录成功");
            jsonObject.put("userMsg", sanitizeConsumer(consumerService.getByUsername(username)));
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "用户名或密码错误");
        return jsonObject;
    }

    @ApiOperation(value = "consumer login status")
    @RequestMapping(value = "/login/status", method = RequestMethod.GET)
    public Object loginStatus(HttpSession session) {
        JSONObject jsonObject = new JSONObject();
        Object usernameObj = session.getAttribute(Consts.NAME);
        if (!(usernameObj instanceof String)) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "未登录");
            return jsonObject;
        }

        Consumer consumer = consumerService.getByUsername((String) usernameObj);
        if (consumer == null) {
            session.removeAttribute(Consts.NAME);
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "未登录");
            return jsonObject;
        }

        jsonObject.put(Consts.CODE, 1);
        jsonObject.put(Consts.MSG, "已登录");
        jsonObject.put("userMsg", sanitizeConsumer(consumer));
        return jsonObject;
    }

    @ApiOperation(value = "consumer logout")
    @RequestMapping(value = "/logout", method = RequestMethod.POST)
    public Object logout(HttpServletRequest request) {
        JSONObject jsonObject = new JSONObject();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        jsonObject.put(Consts.CODE, 1);
        jsonObject.put(Consts.MSG, "退出成功");
        return jsonObject;
    }

    private String getTrimmedParameter(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? null : value.trim();
    }

    private Date parseBirth(String birth) {
        if (birth == null || birth.equals("")) {
            return null;
        }
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            return dateFormat.parse(birth);
        } catch (ParseException e) {
            return null;
        }
    }

    private int parseRole(String role) {
        if (role == null || role.equals("")) {
            return 0;
        }
        return Integer.parseInt(role);
    }

    private boolean isCurrentUserAdmin(HttpSession session) {
        if (session == null) {
            return false;
        }
        Object usernameObj = session.getAttribute(Consts.NAME);
        if (!(usernameObj instanceof String)) {
            return false;
        }
        Consumer currentUser = consumerService.getByUsername((String) usernameObj);
        return currentUser != null && currentUser.getRole() != null && currentUser.getRole() == 1;
    }

    private Consumer sanitizeConsumer(Consumer consumer) {
        if (consumer == null) {
            return null;
        }
        consumer.setPassword(null);
        return consumer;
    }

    private List<Consumer> sanitizeConsumers(List<Consumer> consumers) {
        if (consumers == null) {
            return null;
        }
        List<Consumer> safeConsumers = new ArrayList<>(consumers.size());
        for (Consumer consumer : consumers) {
            safeConsumers.add(sanitizeConsumer(consumer));
        }
        return safeConsumers;
    }
}
