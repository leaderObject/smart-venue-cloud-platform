package com.atfangyi.smart.venue.cloud.order.controller;

import com.atfangyi.smart.venue.cloud.model.order.OrderInfo;
import com.atfangyi.smart.venue.cloud.order.service.OrderInfoService;
import com.atfangyi.smart.venue.cloud.result.R;
import com.atfangyi.smart.venue.cloud.result.Result;
import com.atfangyi.smart.venue.cloud.vo.order.OrderCountQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderQueryVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <p>
 * 订单表 前端控制器
 * </p>
 *
 * @author 方毅
 * @since 2025-09-30 14:20:08
 */
@RestController
@RequestMapping("/order/order-info")
public class OrderInfoController {

    @Autowired
    private OrderInfoService orderInfoService;

    @PostMapping("/submitOrder/{patientId}/{scheduleId}")
    @ApiOperation("生成订单")
    public Result submitOrder(@PathVariable Long patientId, @PathVariable String scheduleId, @RequestHeader("token") String token) {
        Object object = orderInfoService.submitOrder(patientId, scheduleId, token);
        Result<Object> ok = Result.ok();
        ok.setMessage("预约成功");
        ok.setData(object);
        return ok;
    }

    @PostMapping("/queryAllOrdersDetail/{page}/{limit}")
    @ApiOperation("查询当前用户所有的挂号记录")
    public R queryAllOrdersDetail(@PathVariable Long page,
                                  @PathVariable Long limit,
                                  @RequestBody OrderQueryVo orderQueryVo,
                                  @RequestHeader("token") String token) {
        return R.ok("pageModel", orderInfoService.queryAllOrdersDetail(page, limit, orderQueryVo, token));
    }

    @GetMapping("/detail/{OrderId}")
    @ApiOperation("查询订单详情")
    public R detail(@PathVariable Long OrderId) {
        OrderInfo orderInfo = orderInfoService.getById(OrderId);
        orderInfo.getParam().put("orderStatusString", orderInfo.getOrderStatus() == 0 ? "待支付" : "已支付");
        return R.ok("orderInfo", orderInfo);
    }


    @PostMapping("/dataModel")
    @ApiOperation("查询数据模型")
    public Map<String, Object> dataModel(@RequestBody OrderCountQueryVo orderCountQueryVo) {
        Map<String, Object> objectMap = orderInfoService.dataModel(orderCountQueryVo);
        return objectMap;
    }


}
