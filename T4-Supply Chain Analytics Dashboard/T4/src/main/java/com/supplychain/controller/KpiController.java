package com.supplychain.controller;

import com.supplychain.model.KpiMetric;
import com.supplychain.service.KpiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/kpi")
@RequiredArgsConstructor
public class KpiController {

    private final KpiService kpiService;

    @GetMapping
    public String listKpis(Model model) {
        model.addAttribute("kpis", kpiService.getAllKpiDtos());
        model.addAttribute("newKpi", new KpiMetric());
        return "dashboard/kpi";
    }

    @PostMapping("/save")
    public String saveKpi(@ModelAttribute("newKpi") KpiMetric kpiMetric, RedirectAttributes redirectAttributes) {
        kpiService.save(kpiMetric);
        redirectAttributes.addFlashAttribute("successMessage", "KPI metric saved.");
        return "redirect:/kpi";
    }
}
