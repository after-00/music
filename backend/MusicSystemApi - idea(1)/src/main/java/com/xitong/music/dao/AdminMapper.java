package com.xitong.music.dao;

import com.xitong.music.pojo.Admin;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * 绠＄悊鍛楧ao
 */
@Repository
public interface AdminMapper {
    /**
     *楠岃瘉瀵嗙爜鏄惁姝ｇ‘
     */
    public int verifyPassword(@Param("name") String name, @Param("password") String password);

    /**
     * 鏍规嵁绠＄悊鍛樿处鍙锋煡璇?
     */
    public Admin getByName(@Param("name") String name);
}
