package com.atfangyi.smart.venue.cloud.hosp.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.atfangyi.smart.venue.cloud.exception.YyghlException;
import com.atfangyi.smart.venue.cloud.hosp.repository.DepartmentMongoRepository;
import com.atfangyi.smart.venue.cloud.hosp.repository.HospitalMongoRepository;
import com.atfangyi.smart.venue.cloud.hosp.repository.ScheduleMongoRepository;
import com.atfangyi.smart.venue.cloud.hosp.service.DepartmentService;
import com.atfangyi.smart.venue.cloud.hosp.service.HospitalService;
import com.atfangyi.smart.venue.cloud.hosp.service.HospitalSetService;
import com.atfangyi.smart.venue.cloud.hosp.service.ScheduleService;
import com.atfangyi.smart.venue.cloud.model.hosp.*;
import com.atfangyi.smart.venue.cloud.result.ResultEnum;
import com.atfangyi.smart.venue.cloud.vo.hosp.BookingScheduleRuleVo;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleOrderVo;
import com.atfangyi.smart.venue.cloud.vo.hosp.ScheduleQueryVo;
import com.atfangyi.smart.venue.cloud.vo.order.OrderMqVo;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.DateTimeConstants;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/*
 * @Author:  方毅
 * @date:  2025/9/15 20:58
 */
@Service
@Slf4j
public class ScheduleServiceImpl implements ScheduleService {

    @Autowired
    private ScheduleMongoRepository scheduleMongoRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private HospitalMongoRepository hospitalMongoRepository;

    @Autowired
    private DepartmentService departmentService;


    @Autowired
    private DepartmentMongoRepository departmentMongoRepository;


    @Override
    public void saveSchedule(Map<String, Object> paramMap) {
        if (paramMap == null) {
            log.error("数据出现异常{}", paramMap);
            throw new YyghlException(20001, "数据出现异常");
        }
        String jsonString = JSONObject.toJSONString(paramMap);
        /**
         * 上传的数据转换成Schedule
         */
        Schedule schedule = JSONObject.parseObject(jsonString, Schedule.class);
        /**
         * mongo中查询的数据
         */
        Schedule hoscode = scheduleMongoRepository.findByHoscodeAndHosScheduleId(paramMap.get("hoscode").toString(), paramMap.get("hosScheduleId").toString());
        /**
         * mongo 中没有该数据
         */
        schedule.setUpdateTime(new Date());
        if (hoscode == null) {
            schedule.setCreateTime(new Date());
            scheduleMongoRepository.save(schedule);
        } else {
            schedule.setId(hoscode.getId());
            scheduleMongoRepository.save(schedule);
        }
    }

    @Override
    public Page<Schedule> findByHoscode(Map<String, Object> paramMap) {
        Schedule schedule = new Schedule();
        schedule.setHoscode(paramMap.get("hoscode").toString());
        PageRequest pageRequest = PageRequest.of(Math.toIntExact(Integer.valueOf(paramMap.get("page").toString())), Integer.valueOf(paramMap.get("limit").toString()), Sort.by(Sort.Order.desc("createTime")));
        return scheduleMongoRepository.findAll(Example.of(schedule, ExampleMatcher.matching().withStringMatcher(ExampleMatcher.StringMatcher.DEFAULT)), pageRequest);
    }

    @Override
    public void remove(Map<String, Object> objectMap) {
        String hoscode = objectMap.get("hoscode").toString();
        String hosScheduleId = objectMap.get("hosScheduleId").toString();
        if (scheduleMongoRepository.removeByHoscodeAndHosScheduleId(hoscode, hosScheduleId) <= 0) {
            log.error("hoscode,{},hosScheduleId,{}", hoscode, hosScheduleId);
            throw new YyghlException(20001, "数据不存在");
        }
    }

    @Override
    public Map<String, Object> querySchedulePage(Integer page, Integer limit, String hosCode, String depCode) {
        limit = 5;
        ScheduleQueryVo scheduleQueryVo = new ScheduleQueryVo();
        scheduleQueryVo.setHoscode(hosCode);
        scheduleQueryVo.setDepcode(depCode);

        HashMap<String, Object> map = new HashMap<>();
        Criteria criteria = Criteria.where("hoscode").is(hosCode).and("depcode").is(depCode);
        Aggregation aggregation = Aggregation.newAggregation(Aggregation.match(criteria), Aggregation.group("workDate").first("workDate").as("workDate").count().as("docCount").sum("reservedNumber").as("reservedNumber").sum("availableNumber").as("availableNumber"), Aggregation.skip((page - 1) * limit), Aggregation.limit(limit), Aggregation.sort(Sort.Direction.ASC, "workDate"));

        AggregationResults<BookingScheduleRuleVo> aggregate = mongoTemplate.aggregate(aggregation, Schedule.class, BookingScheduleRuleVo.class);
        List<BookingScheduleRuleVo> mappedResults = aggregate.getMappedResults();
        if (mappedResults != null) {
            scheduleQueryVo.setWorkDate(mappedResults.get(0).getWorkDate());
            mappedResults.stream().map(bookingScheduleRuleVo -> {
                bookingScheduleRuleVo.setDayOfWeek(this.getDayOfWeek(new DateTime(bookingScheduleRuleVo.getWorkDate())));
                return bookingScheduleRuleVo;
            }).collect(Collectors.toList());
        } else {
            log.info("数据出现异常{}", mappedResults);
        }
        //设置最终数据，进行返回
        map.put("bookingScheduleRuleList", mappedResults);
        map.put("total", mongoTemplate.aggregate(Aggregation.newAggregation(Aggregation.match(criteria), Aggregation.group("workDate").first("workDate").as("workDate")), Schedule.class, BookingScheduleRuleVo.class).getMappedResults().size());
        map.put("hosname", hospitalMongoRepository.findByHoscode(hosCode).getHosname());
        map.put("scheduleList", this.queryScheduleDetail(scheduleQueryVo));
        return map;
    }

    @Override
    public List<Schedule> queryScheduleDetail(ScheduleQueryVo scheduleQueryVo) {
        if (scheduleQueryVo == null) {
            log.error("数据异常{}", scheduleQueryVo);
            throw new YyghlException(ResultEnum.FAILED);
        }
        Schedule schedule = new Schedule();
        schedule.setHoscode(scheduleQueryVo.getHoscode());
        schedule.setDepcode(scheduleQueryVo.getDepcode());
        schedule.setWorkDate(scheduleQueryVo.getWorkDate());
        List<Schedule> all = scheduleMongoRepository.findAll(Example.of(schedule));
        log.info("详细信息{}", all);
        return all;
    }

    @Override
    public Map<String, Object> getBookingScheduleRule(Long page, Long limit, String hoscode, String depcode) {
        HashMap<String, Object> map = new HashMap<>();
        /**
         * 获取分页的数据
         */
        Hospital hospital = hospitalMongoRepository.findByHoscode(hoscode);
        BookingRule bookingRule = hospital.getBookingRule();
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Date> paged = page(Integer.valueOf(page.toString()), Integer.valueOf(limit.toString()), bookingRule);
        if (hospital == null) {
            log.error("数据出现异常{}", hospital);
            throw new YyghlException(ResultEnum.DATA_FAILED);
        }
        //获取预约规则
        List<Date> records = paged.getRecords();

        Criteria criteria = Criteria.where("hoscode").is(hoscode).and("depcode").is(depcode).and("workDate").in(records);
        Aggregation aggregation = Aggregation.newAggregation(Aggregation.match(criteria),
                Aggregation.group("workDate").first("workDate").as("workDate").sum("reservedNumber").
                        as("reservedNumber").sum("availableNumber").as("availableNumber").
                        count().as("docCount"), Aggregation.sort(Sort.Direction.ASC, "workDate"));
        List<BookingScheduleRuleVo> mappedResults = mongoTemplate.aggregate(aggregation, Schedule.class, BookingScheduleRuleVo.class).getMappedResults();
        Map<Date, BookingScheduleRuleVo> dateBookingScheduleRuleVoHashMap = new HashMap<>();
        ArrayList<BookingScheduleRuleVo> scheduleRuleVos = new ArrayList<>();
        if (!CollectionUtils.isEmpty(mappedResults)) {
            dateBookingScheduleRuleVoHashMap = mappedResults.stream().collect(Collectors.toMap(BookingScheduleRuleVo::getWorkDate, bookingScheduleRuleVo -> bookingScheduleRuleVo));
        }
        for (int i = 0; i < records.size(); i++) {
            BookingScheduleRuleVo bookingScheduleRuleVo = dateBookingScheduleRuleVoHashMap.get(records.get(i));
            //最后一页最后一条记录为即将预约   状态 0：正常 1：即将放号 -1：当天已停止挂号

            if (bookingScheduleRuleVo == null) {
                bookingScheduleRuleVo = new BookingScheduleRuleVo();
                bookingScheduleRuleVo.setWorkDate(records.get(i));
                bookingScheduleRuleVo.setWorkDateMd(records.get(i));
                bookingScheduleRuleVo.setAvailableNumber(0);
                bookingScheduleRuleVo.setReservedNumber(0);
                bookingScheduleRuleVo.setDayOfWeek(this.getDayOfWeek(new DateTime(records.get(i))));
                bookingScheduleRuleVo.setDocCount(0);
            } else {
                bookingScheduleRuleVo.setDayOfWeek(this.getDayOfWeek(new DateTime(records.get(i))));
                bookingScheduleRuleVo.setWorkDate(records.get(i));
            }
            bookingScheduleRuleVo.setStatus(0);
            if (page == 1 && i == 0) {
                if (new DateTime().isAfter(this.getDateTime(new Date(), bookingRule.getStopTime())))
                    bookingScheduleRuleVo.setStatus(-1);
            }
            if (page == paged.getPages() && i == records.size() - 1) bookingScheduleRuleVo.setStatus(1);
            scheduleRuleVos.add(bookingScheduleRuleVo);
        }
        map.put("bookingScheduleList", scheduleRuleVos);
        map.put("total", paged.getTotal());
        //其他基础数据
        Map<String, String> baseMap = new HashMap<>();
        //医院名称
        baseMap.put("hosname", hospitalMongoRepository.findByHoscode(hoscode).getHosname());
        //科室
        Department department = departmentService.getDepartment(hoscode, depcode);
        //大科室名称
        baseMap.put("bigname", department.getBigname());
        //科室名称
        baseMap.put("depname", department.getDepname());
        //月
        baseMap.put("workDateString", new DateTime().toString("yyyy年MM月"));
        //放号时间
        baseMap.put("releaseTime", bookingRule.getReleaseTime());
        //停号时间
        baseMap.put("stopTime", bookingRule.getStopTime());
        map.put("baseMap", baseMap);
        return map;

    }

    @Override
    public List<Schedule> findScheduleList(String hoscode, String depcode, String workDate) {
        Schedule schedule = new Schedule();
        schedule.setHoscode(hoscode);
        schedule.setDepcode(depcode);
        List<Schedule> repositoryAll = scheduleMongoRepository.findAll(Example.of(schedule));
        if (CollectionUtil.isNotEmpty(repositoryAll)) {
            return repositoryAll.stream().
                    filter(schedule1 -> {
                        log.info("查询到数据{}", schedule1);
                        return new DateTime(schedule1.getWorkDate()).toString("yyyy-MM-dd").equals(workDate);
                    }).collect(Collectors.toList());
        }

        return repositoryAll;
    }

    @Override
    public Object getSchedule(String scheduleId) {
        Schedule schedule = scheduleMongoRepository.findById(scheduleId).get();
        if (schedule != null) {
            Department department = departmentService.getDepartment(schedule.getHoscode(), schedule.getDepcode());
            if (department != null) {
                schedule.getParam().put("depname", department.getDepname());
            }
            Hospital byHoscode = hospitalMongoRepository.findByHoscode(schedule.getHoscode());
            if (byHoscode != null) {
                schedule.getParam().put("hosname", byHoscode.getHosname());
            }
        }
        return schedule;
    }

    @Override
    public ScheduleOrderVo queryScheduleByScheduleId(String scheduleId) {
        Schedule schedule = scheduleMongoRepository.findById(scheduleId).get();
        if (schedule == null) {
            throw new YyghlException(501, "数据异常");
        }
        ScheduleOrderVo scheduleOrderVo = new ScheduleOrderVo();
        BeanUtils.copyProperties(schedule, scheduleOrderVo);
        //查询科室信息
        Department department = departmentMongoRepository.findByDepcode(schedule.getDepcode());
        if (department == null) {
            throw new YyghlException(501, "数据异常");
        }
        //查询医院信息
        Hospital hospital = hospitalMongoRepository.findByHoscode(schedule.getHoscode());
        if (hospital == null) {
            throw new YyghlException(501, "数据异常");
        }
        scheduleOrderVo.setDepname(department.getDepname());
        scheduleOrderVo.setDepcode(department.getDepcode());
        scheduleOrderVo.setHosname(hospital.getHosname());
        scheduleOrderVo.setQuitTime(this.getDateTime(new DateTime(schedule.getWorkDate()).plusDays(hospital.getBookingRule().getQuitDay()).toDate(),
                hospital.getBookingRule().getQuitTime()).toDate());
        scheduleOrderVo.setReserveTime(schedule.getWorkTime());
        scheduleOrderVo.setReserveDate(schedule.getWorkDate());
        Date workDate = schedule.getWorkDate();
        String stopTime = hospital.getBookingRule().getStopTime();
        scheduleOrderVo.setStopTime(this.getDateTime(workDate, stopTime).toDate());
        return scheduleOrderVo;
    }

    @Override
    public void updateSchedule(OrderMqVo orderMqVo) {
        String scheduleId = orderMqVo.getScheduleId();
        Schedule schedule = scheduleMongoRepository.findById(scheduleId).get();
        schedule.setAvailableNumber(orderMqVo.getAvailableNumber());
        orderMqVo.setReservedNumber(orderMqVo.getReservedNumber());
        log.info("{}", orderMqVo);
        scheduleMongoRepository.save(schedule);
    }

    @Override
    public void updateScheduleById(OrderMqVo orderMqVo) {
        Schedule schedule = scheduleMongoRepository.findById(orderMqVo.getScheduleId()).get();
        schedule.setAvailableNumber(orderMqVo.getAvailableNumber() + 1);
        scheduleMongoRepository.save(schedule);
    }

    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<Date> page(Integer page, Integer limit, BookingRule bookingRule) {
        //获取该医院的预约周期
        Integer cycle = bookingRule.getCycle();
        DateTime dateTime = this.getDateTime(new Date(), bookingRule.getReleaseTime());
        if (new DateTime().isAfter(dateTime)) cycle++;
        //所有的预约时间
        ArrayList<Date> dates = new ArrayList<>();
        for (int i = 0; i < cycle; i++) {
            String string = new DateTime().plusDays(i).toString("yyyy-MM-dd");
            dates.add(new DateTime(string).toDate());
        }
        /**
         * 该页的预约信息
         */
        ArrayList<Date> dateArrayList = new ArrayList<>();
        int start = (page - 1) * limit;
        int end = start + limit;
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Date> objectPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, limit, cycle);
        if (end > objectPage.getTotal()) end = (int) objectPage.getTotal();
        for (int i = start; i < end; i++) {
            dateArrayList.add(dates.get(i));
        }
        objectPage.setRecords(dateArrayList);

        return objectPage;
    }

    /**
     * 2
     * 将Date日期（yyyy-MM-dd HH:mm）转换为DateTime
     * 3
     */
    private DateTime getDateTime(Date date, String timeString) {

        String dateTimeString = new DateTime(date).toString("yyyy-MM-dd") + " " + timeString;

        DateTime dateTime = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm").parseDateTime(dateTimeString);

        return dateTime;

    }

    /**
     * 根据日期获取周几数据
     *
     * @param dateTime
     * @return
     */
    private String getDayOfWeek(DateTime dateTime) {
        String dayOfWeek = "";
        switch (dateTime.getDayOfWeek()) {
            case DateTimeConstants.SUNDAY:
                dayOfWeek = "周日";
                break;
            case DateTimeConstants.MONDAY:
                dayOfWeek = "周一";
                break;
            case DateTimeConstants.TUESDAY:
                dayOfWeek = "周二";
                break;
            case DateTimeConstants.WEDNESDAY:
                dayOfWeek = "周三";
                break;
            case DateTimeConstants.THURSDAY:
                dayOfWeek = "周四";
                break;
            case DateTimeConstants.FRIDAY:
                dayOfWeek = "周五";
                break;
            case DateTimeConstants.SATURDAY:
                dayOfWeek = "周六";
            default:
                break;
        }
        return dayOfWeek;
    }

}
