package com.lab.reservation.service;

import com.lab.reservation.dto.*;
import com.lab.reservation.entity.*;
import com.lab.reservation.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 统计服务类
 * 
 * @author System
 */
@Service
public class StatisticsService {

    private final ReservationRepository reservationRepository;
    private final LaboratoryRepository laboratoryRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentBorrowRepository equipmentBorrowRepository;
    private final UserRepository userRepository;

    public StatisticsService(ReservationRepository reservationRepository,
                           LaboratoryRepository laboratoryRepository,
                           EquipmentRepository equipmentRepository,
                           EquipmentBorrowRepository equipmentBorrowRepository,
                           UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.laboratoryRepository = laboratoryRepository;
        this.equipmentRepository = equipmentRepository;
        this.equipmentBorrowRepository = equipmentBorrowRepository;
        this.userRepository = userRepository;
    }

    /**
     * 每日预约统计
     */
    public List<DailyReservationStatisticsDTO> getDailyReservationStatistics(LocalDate date) {
        // 查询当天的所有预约
        List<Reservation> reservations = reservationRepository.findAll()
            .stream()
            .filter(r -> !r.getDeleted() && r.getStatus() == 1)
            .filter(r -> r.getStartTime().toLocalDate().equals(date))
            .collect(Collectors.toList());

        // 按时间段统计（每小时一个时间段）
        List<DailyReservationStatisticsDTO> result = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            int finalHour = hour;
            long count = reservations.stream()
                .filter(r -> {
                    int startHour = r.getStartTime().getHour();
                    int endHour = r.getEndTime().getHour();
                    return startHour <= finalHour && endHour >= finalHour;
                })
                .count();

            String timeSlot = String.format("%02d:00-%02d:00", hour, hour + 1);
            result.add(new DailyReservationStatisticsDTO(timeSlot, count));
        }

        return result;
    }

    /**
     * 月度预约统计
     */
    public List<MonthlyReservationStatisticsDTO> getMonthlyReservationStatistics(String yearMonth) {
        // 解析年月
        String[] parts = yearMonth.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        // 查询该月的所有预约
        List<Reservation> reservations = reservationRepository.findAll()
            .stream()
            .filter(r -> !r.getDeleted() && r.getStatus() == 1)
            .filter(r -> r.getStartTime().isAfter(startDateTime.minusSeconds(1)) && 
                        r.getStartTime().isBefore(endDateTime.plusSeconds(1)))
            .collect(Collectors.toList());

        // 按日期统计
        List<MonthlyReservationStatisticsDTO> result = new ArrayList<>();
        for (int day = 1; day <= endDate.getDayOfMonth(); day++) {
            LocalDate currentDate = LocalDate.of(year, month, day);
            long count = reservations.stream()
                .filter(r -> r.getStartTime().toLocalDate().equals(currentDate))
                .count();

            result.add(new MonthlyReservationStatisticsDTO(
                currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                count
            ));
        }

        return result;
    }

    /**
     * 学期预约统计
     */
    @SuppressWarnings("null")
    public List<SemesterReservationStatisticsDTO> getSemesterReservationStatistics(String semester) {
        // 解析学期，格式：2023-2024-1 或 2023-2024-2
        String[] parts = semester.split("-");
        int startYear = Integer.parseInt(parts[0]);
        int endYear = Integer.parseInt(parts[1]);
        int semesterNum = Integer.parseInt(parts[2]);

        // 计算学期开始和结束日期
        LocalDate startDate, endDate;
        if (semesterNum == 1) {
            // 第一学期：9月1日 - 次年1月31日
            startDate = LocalDate.of(startYear, 9, 1);
            endDate = LocalDate.of(endYear, 1, 31);
        } else {
            // 第二学期：2月1日 - 7月31日
            startDate = LocalDate.of(endYear, 2, 1);
            endDate = LocalDate.of(endYear, 7, 31);
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        // 查询该学期的所有预约
        List<Reservation> reservations = reservationRepository.findAll()
            .stream()
            .filter(r -> !r.getDeleted() && r.getStatus() == 1)
            .filter(r -> r.getStartTime().isAfter(startDateTime.minusSeconds(1)) && 
                        r.getStartTime().isBefore(endDateTime.plusSeconds(1)))
            .collect(Collectors.toList());

        // 按实验室统计
        return reservations.stream()
            .collect(Collectors.groupingBy(
                r -> r.getLaboratory().getId(),
                Collectors.counting()
            ))
            .entrySet()
            .stream()
            .map(entry -> {
                Long labId = entry.getKey();

                Laboratory lab = laboratoryRepository.findById(labId)
                    .filter(l -> !l.getDeleted())
                    .orElse(null);

                if (lab != null) {
                    SemesterReservationStatisticsDTO dto = new SemesterReservationStatisticsDTO();
                    dto.setLabId(labId);
                    dto.setLabName(lab.getLabName());
                    dto.setLabNumber(lab.getLabNumber());
                    dto.setReservationCount(entry.getValue());
                    return dto;
                }
                return null;
            })
            .filter(dto -> dto != null)
            .sorted(Comparator.comparing(SemesterReservationStatisticsDTO::getReservationCount).reversed())
            .collect(Collectors.toList());
    }

    /**
     * 实验室使用率统计
     */
    @SuppressWarnings("null")
    public List<LaboratoryUsageStatisticsDTO> getLaboratoryUsageStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        // 获取统计信息
        List<Object[]> statistics = reservationRepository.getStatisticsByDateRange(startDateTime, endDateTime);
        List<LaboratoryUsageStatisticsDTO> result = new ArrayList<>();

        // 计算总天数
        long totalDays = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;

        for (Object[] stat : statistics) {
            Long labId = (Long) stat[0];
            Long hours = stat[2] != null ? ((Number) stat[2]).longValue() : 0L;

            Laboratory lab = laboratoryRepository.findById(labId)
                .filter(l -> !l.getDeleted())
                .orElse(null);

            if (lab != null) {
                LaboratoryUsageStatisticsDTO dto = new LaboratoryUsageStatisticsDTO();
                dto.setLabId(labId);
                dto.setLabName(lab.getLabName());
                dto.setLabNumber(lab.getLabNumber());
                dto.setTotalHours(hours);

                // 计算使用率（假设每天开放8小时）
                long totalAvailableHours = totalDays * 8;
                double usageRate = totalAvailableHours > 0 ? (hours.doubleValue() / totalAvailableHours) * 100 : 0.0;
                dto.setUsageRate(Math.min(usageRate, 100.0));

                result.add(dto);
            }
        }

        return result;
    }

    /**
     * 设备使用统计
     */
    public List<EquipmentUsageStatisticsDTO> getEquipmentUsageStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        // 获取所有未删除的设备
        List<Equipment> equipmentList = equipmentRepository.findAll()
            .stream()
            .filter(e -> !e.getDeleted())
            .collect(Collectors.toList());

        List<EquipmentUsageStatisticsDTO> result = new ArrayList<>();

        for (Equipment equipment : equipmentList) {
            // 统计借用次数
            Long borrowCount = equipmentBorrowRepository.countBorrowsByEquipmentAndDateRange(
                equipment.getId(), startDateTime, endDateTime);

            // 计算总使用时长
            List<EquipmentBorrow> borrows = equipmentBorrowRepository.findAll()
                .stream()
                .filter(b -> !b.getDeleted() && b.getEquipment().getId().equals(equipment.getId()))
                .filter(b -> b.getBorrowTime().isAfter(startDateTime.minusSeconds(1)) && 
                            b.getBorrowTime().isBefore(endDateTime.plusSeconds(1)))
                .filter(b -> b.getActualReturnTime() != null || b.getStatus() == 1)
                .collect(Collectors.toList());

            long totalHours = borrows.stream()
                .mapToLong(b -> {
                    LocalDateTime returnTime = b.getActualReturnTime() != null ? 
                        b.getActualReturnTime() : LocalDateTime.now();
                    return java.time.temporal.ChronoUnit.HOURS.between(b.getBorrowTime(), returnTime);
                })
                .sum();

            EquipmentUsageStatisticsDTO dto = new EquipmentUsageStatisticsDTO();
            dto.setEquipmentId(equipment.getId());
            dto.setEquipmentName(equipment.getEquipmentName());
            dto.setEquipmentNumber(equipment.getEquipmentNumber());
            dto.setBorrowCount(borrowCount != null ? borrowCount : 0L);
            dto.setTotalHours(totalHours);

            result.add(dto);
        }

        return result;
    }

    /**
     * 用户活跃度统计
     */
    @SuppressWarnings("null")
    public List<UserActivityStatisticsDTO> getUserActivityStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        // 查询该时间范围内的所有预约
        List<Reservation> reservations = reservationRepository.findAll()
            .stream()
            .filter(r -> !r.getDeleted() && r.getStatus() == 1)
            .filter(r -> r.getStartTime().isAfter(startDateTime.minusSeconds(1)) && 
                        r.getStartTime().isBefore(endDateTime.plusSeconds(1)))
            .collect(Collectors.toList());

        // 按用户统计
        List<UserActivityStatisticsDTO> result = reservations.stream()
            .collect(Collectors.groupingBy(
                r -> r.getUser().getId(),
                Collectors.counting()
            ))
            .entrySet()
            .stream()
            .map(entry -> {
                Long userId = entry.getKey();

                User user = userRepository.findById(userId)
                    .filter(u -> !u.getDeleted())
                    .orElse(null);

                if (user != null) {
                    UserActivityStatisticsDTO dto = new UserActivityStatisticsDTO();
                    dto.setUserId(userId);
                    dto.setUserName(user.getRealName() != null ? 
                        user.getRealName() : user.getUsername());
                    dto.setUserNumber(user.getUserNumber());
                    dto.setReservationCount(entry.getValue());
                    return dto;
                }
                return null;
            })
            .filter(dto -> dto != null)
            .sorted(Comparator.comparing(UserActivityStatisticsDTO::getReservationCount).reversed())
            .collect(Collectors.toList());

        // 设置排名
        for (int i = 0; i < result.size(); i++) {
            result.get(i).setRank(i + 1);
        }

        return result;
    }

    /**
     * 导出统计报表
     */
    public void exportStatistics(ExportRequestDTO dto, jakarta.servlet.http.HttpServletResponse response) 
            throws java.io.IOException {
        // 根据报表类型导出不同的数据
        switch (dto.getReportType()) {
            case "reservation":
                exportReservationReport(dto, response);
                break;
            case "laboratory":
                exportLaboratoryReport(dto, response);
                break;
            case "equipment":
                exportEquipmentReport(dto, response);
                break;
            case "user":
                exportUserReport(dto, response);
                break;
            default:
                throw new com.lab.reservation.exception.BusinessException("INVALID_REPORT_TYPE", "无效的报表类型");
        }
    }

    /**
     * 导出预约报表
     */
    private void exportReservationReport(ExportRequestDTO dto, jakarta.servlet.http.HttpServletResponse response) 
            throws java.io.IOException {
        List<Reservation> reservations = reservationRepository.findAll()
            .stream()
            .filter(r -> !r.getDeleted() && r.getStatus() == 1)
            .filter(r -> r.getStartTime().toLocalDate().isAfter(dto.getStartDate().minusDays(1)) && 
                        r.getStartTime().toLocalDate().isBefore(dto.getEndDate().plusDays(1)))
            .collect(Collectors.toList());

        String[] headers = {"预约ID", "用户", "实验室", "开始时间", "结束时间", "用途", "状态"};
        com.lab.reservation.utils.ExcelUtil.exportExcel(
            response,
            "预约统计报表",
            "预约记录",
            headers,
            reservations,
            (row, reservation, style) -> {
                int col = 0;
                row.createCell(col++).setCellValue(reservation.getId());
                row.createCell(col++).setCellValue(
                    reservation.getUser().getRealName() != null ? 
                    reservation.getUser().getRealName() : reservation.getUser().getUsername());
                row.createCell(col++).setCellValue(reservation.getLaboratory().getLabName());
                row.createCell(col++).setCellValue(reservation.getStartTime().toString());
                row.createCell(col++).setCellValue(reservation.getEndTime().toString());
                row.createCell(col++).setCellValue(reservation.getPurpose() != null ? reservation.getPurpose() : "");
                row.createCell(col++).setCellValue(getStatusText(reservation.getStatus()));
            }
        );
    }

    /**
     * 导出实验室报表
     */
    private void exportLaboratoryReport(ExportRequestDTO dto, jakarta.servlet.http.HttpServletResponse response) 
            throws java.io.IOException {
        List<LaboratoryUsageStatisticsDTO> statistics = getLaboratoryUsageStatistics(
            dto.getStartDate(), dto.getEndDate());

        String[] headers = {"实验室ID", "实验室名称", "实验室编号", "总使用时长(小时)", "使用率(%)"};
        com.lab.reservation.utils.ExcelUtil.exportExcel(
            response,
            "实验室使用统计报表",
            "实验室统计",
            headers,
            statistics,
            (row, stat, style) -> {
                int col = 0;
                row.createCell(col++).setCellValue(stat.getLabId());
                row.createCell(col++).setCellValue(stat.getLabName());
                row.createCell(col++).setCellValue(stat.getLabNumber());
                row.createCell(col++).setCellValue(stat.getTotalHours());
                row.createCell(col++).setCellValue(String.format("%.2f", stat.getUsageRate()));
            }
        );
    }

    /**
     * 导出设备报表
     */
    private void exportEquipmentReport(ExportRequestDTO dto, jakarta.servlet.http.HttpServletResponse response) 
            throws java.io.IOException {
        List<EquipmentUsageStatisticsDTO> statistics = getEquipmentUsageStatistics(
            dto.getStartDate(), dto.getEndDate());

        String[] headers = {"设备ID", "设备名称", "设备编号", "借用次数", "总使用时长(小时)"};
        com.lab.reservation.utils.ExcelUtil.exportExcel(
            response,
            "设备使用统计报表",
            "设备统计",
            headers,
            statistics,
            (row, stat, style) -> {
                int col = 0;
                row.createCell(col++).setCellValue(stat.getEquipmentId());
                row.createCell(col++).setCellValue(stat.getEquipmentName());
                row.createCell(col++).setCellValue(stat.getEquipmentNumber());
                row.createCell(col++).setCellValue(stat.getBorrowCount());
                row.createCell(col++).setCellValue(stat.getTotalHours());
            }
        );
    }

    /**
     * 导出用户报表
     */
    private void exportUserReport(ExportRequestDTO dto, jakarta.servlet.http.HttpServletResponse response) 
            throws java.io.IOException {
        List<UserActivityStatisticsDTO> statistics = getUserActivityStatistics(
            dto.getStartDate(), dto.getEndDate());

        String[] headers = {"排名", "用户ID", "用户姓名", "学号/工号", "预约次数"};
        com.lab.reservation.utils.ExcelUtil.exportExcel(
            response,
            "用户活跃度统计报表",
            "用户统计",
            headers,
            statistics,
            (row, stat, style) -> {
                int col = 0;
                row.createCell(col++).setCellValue(stat.getRank());
                row.createCell(col++).setCellValue(stat.getUserId());
                row.createCell(col++).setCellValue(stat.getUserName());
                row.createCell(col++).setCellValue(stat.getUserNumber() != null ? stat.getUserNumber() : "");
                row.createCell(col++).setCellValue(stat.getReservationCount());
            }
        );
    }

    /**
     * 获取仪表板数据
     */
    public DashboardStatisticsDTO getDashboardStatistics() {
        DashboardStatisticsDTO dto = new DashboardStatisticsDTO();

        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(23, 59, 59);

        // 今日预约数
        long todayReservations = reservationRepository.findAll()
            .stream()
            .filter(r -> !r.getDeleted())
            .filter(r -> r.getStartTime().toLocalDate().equals(today))
            .count();
        dto.setTodayReservations(todayReservations);

        // 待审核预约数
        long pendingReservations = reservationRepository.findAll()
            .stream()
            .filter(r -> !r.getDeleted() && r.getStatus() == 0)
            .count();
        dto.setPendingReservations(pendingReservations);

        // 当前设备借用数
        long activeBorrows = equipmentBorrowRepository.findAll()
            .stream()
            .filter(b -> !b.getDeleted() && b.getStatus() == 0)
            .count();
        dto.setActiveBorrows(activeBorrows);

        // 实验室使用率（今日）
        List<Object[]> todayStats = reservationRepository.getStatisticsByDateRange(todayStart, todayEnd);
        long totalTodayHours = todayStats.stream()
            .mapToLong(stat -> stat[2] != null ? ((Number) stat[2]).longValue() : 0L)
            .sum();
        
        long totalLabs = laboratoryRepository.findAll()
            .stream()
            .filter(l -> !l.getDeleted())
            .count();
        double usageRate = totalLabs > 0 ? (totalTodayHours / (totalLabs * 8.0)) * 100 : 0.0;
        dto.setLaboratoryUsageRate(Math.min(usageRate, 100.0));

        // 总数统计
        dto.setTotalLaboratories((long) totalLabs);
        dto.setTotalEquipments(equipmentRepository.findAll()
            .stream()
            .filter(e -> !e.getDeleted())
            .count());
        dto.setTotalUsers(userRepository.findAll()
            .stream()
            .filter(u -> !u.getDeleted())
            .count());

        return dto;
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        String[] statusTexts = {"待审核", "已通过", "已拒绝", "已取消"};
        return status >= 0 && status < statusTexts.length ? statusTexts[status] : "未知";
    }
}

