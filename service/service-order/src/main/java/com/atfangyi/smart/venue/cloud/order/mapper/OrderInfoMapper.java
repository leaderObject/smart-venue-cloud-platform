package com.atfangyi.smart.venue.cloud.order.mapper;


import com.atfangyi.smart.venue.cloud.model.order.OrderInfo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderQueryVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单表 Mapper 接口
 * </p>
 *
 * @author 方毅
 * @since 2025-09-30 14:20:08
 */
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {

    List<OrderCountVo> dataModel(@Param("orderCountQueryVo") OrderCountQueryVo  orderCountQueryVo);

}
