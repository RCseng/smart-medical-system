package com.huiyi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huiyi.entity.Sale;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SaleMapper extends BaseMapper<Sale> {

    /**
     * 销售地点月度新增趋势
     */
    @Select("SELECT DATE_FORMAT(createtime, '%Y-%m') AS month, COUNT(*) AS value " +
            "FROM sale GROUP BY DATE_FORMAT(createtime, '%Y-%m') ORDER BY month")
    List<Map<String, Object>> selectMonthTrend();
}
