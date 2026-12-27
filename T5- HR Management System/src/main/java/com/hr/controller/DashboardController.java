package com.hr.controller;

import com.hr.model.Department;
import com.hr.model.User;
import com.hr.repository.DepartmentRepository;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.NotificationRepository;
import com.hr.repository.UserRepository;
import com.hr.service.EmployeeService;
import com.hr.service.LeaveService;
import com.hr.service.PayrollService;
import com.hr.service.PerformanceReviewService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final EmployeeService employeeService;
    private final LeaveService leaveService;
    private final PayrollService payrollService;
    private final PerformanceReviewService reviewService;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public DashboardController(EmployeeService employeeService,
                               LeaveService leaveService,
                               PayrollService payrollService,
                               PerformanceReviewService reviewService,
                               DepartmentRepository departmentRepository,
                               EmployeeRepository employeeRepository,
                               UserRepository userRepository,
                               NotificationRepository notificationRepository) {
        this.employeeService = employeeService;
        this.leaveService = leaveService;
        this.payrollService = payrollService;
        this.reviewService = reviewService;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User currentUser = userRepository.findByEmail(auth.getName()).orElseThrow();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("totalEmployees", employeeService.countAll());
        model.addAttribute("pendingLeaves", leaveService.countPending());
        model.addAttribute("monthlyPayrollTotal", payrollService.getTotalProcessedPayroll());
        model.addAttribute("avgRating", String.format("%.1f", reviewService.getAverageRating()));
        model.addAttribute("departmentCount", departmentRepository.count());
        model.addAttribute("unreadNotifications", notificationRepository.countByUserIdAndReadFalse(currentUser.getId()));

        List<Department> departments = departmentRepository.findAll();
        List<String> deptNames = departments.stream().map(Department::getName).toList();
        List<Long> deptCounts = departments.stream()
                .map(d -> employeeRepository.countByDepartmentId(d.getId()))
                .toList();

        model.addAttribute("deptNames", deptNames);
        model.addAttribute("deptCounts", deptCounts);

        return "dashboard";
    }
}
