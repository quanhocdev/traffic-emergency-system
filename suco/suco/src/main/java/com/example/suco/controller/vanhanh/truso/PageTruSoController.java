
package com.example.suco.controller.vanhanh.truso;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.suco.config.AppConfig;
import com.example.suco.model.TruSo;
import com.example.suco.repository.vanhanh.TruSoRepository;

@Controller
@RequestMapping("/truso")
public class PageTruSoController {

    @Autowired
    private AppConfig appConfig;

    @Autowired
    private TruSoRepository truSoRepository;

    @GetMapping("/login")
    public String trangLogin() {
        return "truso/login";
    }

    private TruSo getTruSo(String principal, Model model) {
        if (principal == null || principal.isBlank()) {
            return null;
        }

        try {
            Long truSoId = Long.parseLong(principal);

            TruSo truSo = truSoRepository.findById(truSoId)
                    .orElse(null);

            if (truSo != null) {
                model.addAttribute("truSo", truSo);
            }

            return truSo;

        } catch (NumberFormatException e) {
            return null;
        }
    }

    @GetMapping("/trang-chu")
    public String trangChu(
            @AuthenticationPrincipal String principal,
            Model model) {

        TruSo truSo = getTruSo(principal, model);

        if (truSo == null) {
            return "redirect:/truso/login?error=session_expired";
        }

        model.addAttribute("mapboxToken", appConfig.getMapboxToken());

        return "truso/trang-chu";
    }

    @GetMapping("/da-tiep-nhan")
    public String daTiepNhan(
            @AuthenticationPrincipal String principal,
            Model model) {

        return getTruSo(principal, model) == null
                ? "redirect:/truso/login?error=session_expired"
                : "truso/da-tiep-nhan";
    }

    @GetMapping("/dang-di-chuyen")
    public String dangDiChuyen(
            @AuthenticationPrincipal String principal,
            Model model) {

        return getTruSo(principal, model) == null
                ? "redirect:/truso/login?error=session_expired"
                : "truso/dang-di-chuyen";
    }

    @GetMapping("/dang-xu-ly")
    public String dangXuLy(
            @AuthenticationPrincipal String principal,
            Model model) {

        return getTruSo(principal, model) == null
                ? "redirect:/truso/login?error=session_expired"
                : "truso/dang-xu-ly";
    }

    @GetMapping("/da-xu-ly")
    public String daXuLy(
            @AuthenticationPrincipal String principal,
            Model model) {

        return getTruSo(principal, model) == null
                ? "redirect:/truso/login?error=session_expired"
                : "truso/da-xu-ly";
    }

    @GetMapping("/huy-xu-ly")
    public String huyXuLy(
            @AuthenticationPrincipal String principal,
            Model model) {

        return getTruSo(principal, model) == null
                ? "redirect:/truso/login?error=session_expired"
                : "truso/huy-xu-ly";
    }
}
