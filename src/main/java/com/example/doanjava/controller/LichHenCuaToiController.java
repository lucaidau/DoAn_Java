package com.example.doanjava.controller;

import com.example.doanjava.service.LichHenCuaToiService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/patient/appointments")
public class LichHenCuaToiController {
    private final LichHenCuaToiService lichHenCuaToiService;

    public LichHenCuaToiController(LichHenCuaToiService lichHenCuaToiService) {
        this.lichHenCuaToiService = lichHenCuaToiService;
    }

    @GetMapping
    public String hienThiLichHen(
            Authentication authentication,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(required = false) Long specialtyId,
            @RequestParam(defaultValue = "all-time") String period,
            Model model) {
        String tuKhoa = search == null ? "" : search.trim();
        String trangThai = status == null || status.isBlank() ? "ALL" : status.toUpperCase(Locale.ROOT);
        String kyHan = period == null || period.isBlank() ? "all-time" : period.toLowerCase(Locale.ROOT);
        LichHenCuaToiService.DuLieuTrang duLieu =
                lichHenCuaToiService.layDuLieu(authentication, tuKhoa, trangThai, specialtyId, kyHan);
        model.addAttribute("benhNhan", duLieu.benhNhan());
        model.addAttribute("lichHens", duLieu.lichHens());
        model.addAttribute("chuyenKhoas", duLieu.chuyenKhoas());
        model.addAttribute("tongTatCa", duLieu.tongTatCa());
        model.addAttribute("sapToi", duLieu.sapToi());
        model.addAttribute("choXacNhan", duLieu.choXacNhan());
        model.addAttribute("daKham", duLieu.daKham());
        model.addAttribute("daHuy", duLieu.daHuy());
        model.addAttribute("search", tuKhoa);
        model.addAttribute("status", trangThai);
        model.addAttribute("specialtyId", specialtyId);
        model.addAttribute("period", kyHan);
        return "BenhNhan/LichHenCuaToi";
    }

    @PostMapping("/{id}/cancel")
    public String huyLichHen(@PathVariable Long id, Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            lichHenCuaToiService.huyLichHen(authentication, id);
            redirectAttributes.addFlashAttribute("thanhCong", "Đã hủy lịch hẹn.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("loi", ex.getMessage());
        }
        return "redirect:/patient/appointments";
    }

    @GetMapping("/{id}/edit")
    public String hienThiChinhSua(@PathVariable Long id, Authentication authentication,
                                  Model model, RedirectAttributes redirectAttributes) {
        try {
            LichHenCuaToiService.DuLieuChinhSua duLieu =
                    lichHenCuaToiService.layDuLieuChinhSua(authentication, id);
            model.addAttribute("lich", duLieu.lichHen());
            model.addAttribute("luaChonGios", duLieu.luaChonGios());
            model.addAttribute("luaChonHienTai", duLieu.lichHen().getLichLamViec() == null
                    ? "" : duLieu.lichHen().getLichLamViec().getId() + "|"
                    + duLieu.lichHen().getKhungGioKham());
            return "BenhNhan/SuaLichHen";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("loi", ex.getMessage());
            return "redirect:/patient/appointments";
        }
    }

    @PostMapping("/{id}/edit")
    public String chinhSuaLichHen(@PathVariable Long id, Authentication authentication,
                                  @RequestParam String luaChonGio,
                                  @RequestParam String trieuChung,
                                  RedirectAttributes redirectAttributes) {
        try {
            int dauNgan = luaChonGio.indexOf('|');
            if (dauNgan <= 0 || dauNgan == luaChonGio.length() - 1) {
                throw new IllegalArgumentException("Vui lòng chọn ca khám và khung giờ hợp lệ.");
            }
            Long lichLamViecId = Long.valueOf(luaChonGio.substring(0, dauNgan));
            String khungGio = luaChonGio.substring(dauNgan + 1);
            lichHenCuaToiService.chinhSuaLichHen(
                    authentication, id, lichLamViecId, khungGio, trieuChung);
            redirectAttributes.addFlashAttribute("thanhCong", "Đã cập nhật lịch hẹn.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("loi", ex.getMessage());
            return "redirect:/patient/appointments/" + id + "/edit";
        }
        return "redirect:/patient/appointments";
    }
}
