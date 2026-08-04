package com.huiyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.huiyi.entity.Doctor;
import com.huiyi.vo.DoctorVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {

    /**
     * 分页查询医师（关联账号信息与职称）
     * 不使用 <script> 标签，避免 MyBatis-Plus 分页 COUNT 子查询解析失败
     */
    @Select("SELECT d.id, d.account_id, d.hospital, d.level_id, d.age, d.createtime, " +
            "a.uname, a.realname, dl.name AS levelName " +
            "FROM doctor d " +
            "LEFT JOIN account a ON d.account_id = a.id " +
            "LEFT JOIN doctor_level dl ON d.level_id = dl.id " +
            "WHERE (#{keyword} IS NULL OR #{keyword} = '' " +
            "OR a.realname LIKE CONCAT('%', #{keyword}, '%') " +
            "OR a.uname LIKE CONCAT('%', #{keyword}, '%') " +
            "OR d.hospital LIKE CONCAT('%', #{keyword}, '%') " +
            "OR dl.name LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY d.id DESC")
    IPage<DoctorVO> selectPageWithInfo(Page<?> page, @Param("keyword") String keyword);

    /**
     * 医师职称分布统计
     */
    @Select("SELECT IFNULL(dl.name, '未知') AS name, COUNT(d.id) AS value " +
            "FROM doctor d LEFT JOIN doctor_level dl ON d.level_id = dl.id " +
            "GROUP BY dl.name")
    List<Map<String, Object>> selectLevelStats();

    /**
     * 医院科室分布统计
     */
    @Select("SELECT hospital AS name, COUNT(*) AS value FROM doctor GROUP BY hospital")
    List<Map<String, Object>> selectHospitalStats();
}
