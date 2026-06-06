package com.langcenter.controller;

import com.langcenter.model.Schedule;
import com.langcenter.repository.RoomRepository;
import com.langcenter.repository.ScheduleRepository;
import com.langcenter.repository.SchoolClassRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/admin/schedules")
public class ScheduleController {

    private final ScheduleRepository    scheduleRepo;
    private final SchoolClassRepository classRepo;
    private final RoomRepository        roomRepo;

    public ScheduleController(ScheduleRepository scheduleRepo, 
                              SchoolClassRepository classRepo,
                              RoomRepository roomRepo) {
        this.scheduleRepo = scheduleRepo;
        this.classRepo    = classRepo;
        this.roomRepo     = roomRepo;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Integer classId, Model model) {
        model.addAttribute("allClasses", classRepo.findAllByOrderByIdDesc());
        if (classId != null) {
            model.addAttribute("schedules", scheduleRepo.findBySchoolClassIdOrderByDayOfWeekAscStartTimeAsc(classId));
            model.addAttribute("selectedClassId", classId);
            model.addAttribute("rooms", roomRepo.findAll()); 
        }
        return "admin/schedule-manage";
    }

    @PostMapping("/add")
    @Transactional
    public String add(@RequestParam int classId,
                      @RequestParam int roomId,
                      @RequestParam String dayOfWeek,
                      @RequestParam String startTime,
                      @RequestParam String endTime,
                      RedirectAttributes ra) {
        
        // 1. Kiểm tra logic thời gian (fix lỗi chk_time của DB)
        try {
            // Định dạng giờ chuẩn HH:mm
            LocalTime start = LocalTime.parse(startTime);
            LocalTime end = LocalTime.parse(endTime);
            
            if (!end.isAfter(start)) {
                ra.addFlashAttribute("errorMsg", "Giờ kết thúc phải sau giờ bắt đầu!");
                return "redirect:/admin/schedules?classId=" + classId;
            }
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Định dạng thời gian không hợp lệ!");
            return "redirect:/admin/schedules?classId=" + classId;
        }

        // 2. Kiểm tra xung đột phòng
        long conflicts = scheduleRepo.countConflicts(roomId, dayOfWeek, startTime, endTime, 0);
        if (conflicts > 0) {
            ra.addFlashAttribute("errorMsg", "Phòng đã bị đặt trong khung giờ này!");
            return "redirect:/admin/schedules?classId=" + classId;
        }
        
        // 3. Lưu lịch
        Schedule sc = new Schedule();
        classRepo.findById(classId).ifPresent(sc::setSchoolClass);
        roomRepo.findById(roomId).ifPresent(sc::setRoom);
        
        sc.setDayOfWeek(dayOfWeek);
        sc.setStartTime(startTime);
        sc.setEndTime(endTime);
        scheduleRepo.save(sc);
        
        ra.addFlashAttribute("successMsg", "Đã thêm lịch học.");
        return "redirect:/admin/schedules?classId=" + classId;
    }

    @PostMapping("/delete/{id}")
    @Transactional
    public String delete(@PathVariable int id,
                         @RequestParam(required = false) Integer classId,
                         RedirectAttributes ra) {
        scheduleRepo.deleteById(id);
        ra.addFlashAttribute("successMsg", "Đã xóa buổi học.");
        return "redirect:/admin/schedules" + (classId != null ? "?classId=" + classId : "");
    }
}