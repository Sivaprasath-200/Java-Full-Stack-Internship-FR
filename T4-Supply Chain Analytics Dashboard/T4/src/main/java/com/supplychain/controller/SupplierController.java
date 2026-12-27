package com.supplychain.controller;

import com.supplychain.model.RiskAssessment;
import com.supplychain.model.Supplier;
import com.supplychain.model.SupplierPerformance;
import com.supplychain.service.SupplierService;
import com.supplychain.util.SupplierStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    public String listSuppliers(Model model) {
        model.addAttribute("suppliers", supplierService.findAll());
        return "suppliers/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("supplier", new Supplier());
        model.addAttribute("statuses", SupplierStatus.values());
        return "suppliers/add";
    }

    @PostMapping("/add")
    public String saveSupplier(@Valid @ModelAttribute("supplier") Supplier supplier,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", SupplierStatus.values());
            return "suppliers/add";
        }
        supplierService.save(supplier);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier saved successfully.");
        return "redirect:/suppliers";
    }

    @GetMapping("/{id}")
    public String viewSupplier(@PathVariable Long id, Model model) {
        Supplier supplier = supplierService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid supplier ID: " + id));
        model.addAttribute("supplier", supplier);
        model.addAttribute("performance", supplierService.findPerformanceBySupplierId(id).orElse(new SupplierPerformance()));
        model.addAttribute("risks", supplierService.findRisksBySupplierId(id));
        model.addAttribute("newRisk", new RiskAssessment());
        return "suppliers/detail";
    }

    @PostMapping("/{id}/risk")
    public String addRiskAssessment(@PathVariable Long id,
                                    @ModelAttribute("newRisk") RiskAssessment risk,
                                    RedirectAttributes redirectAttributes) {
        Supplier supplier = supplierService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid supplier ID: " + id));
        risk.setSupplier(supplier);
        supplierService.saveRiskAssessment(risk);
        redirectAttributes.addFlashAttribute("successMessage", "Risk assessment added.");
        return "redirect:/suppliers/" + id;
    }

    @GetMapping("/performance")
    public String performanceScorecards(Model model) {
        model.addAttribute("performances", supplierService.findAllPerformances());
        return "suppliers/performance";
    }

    @PostMapping("/delete/{id}")
    public String deleteSupplier(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        supplierService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier removed.");
        return "redirect:/suppliers";
    }
}
