package com.hr.config;

import com.hr.model.*;
import com.hr.repository.*;
import com.hr.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final PayrollRepository payrollRepository;
    private final PerformanceReviewRepository performanceReviewRepository;
    private final AttendanceRepository attendanceRepository;
    private final ExpenseRepository expenseRepository;
    private final TrainingRepository trainingRepository;
    private final EmployeeTrainingRepository employeeTrainingRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           DepartmentRepository departmentRepository,
                           EmployeeRepository employeeRepository,
                           LeaveBalanceRepository leaveBalanceRepository,
                           LeaveRequestRepository leaveRequestRepository,
                           PayrollRepository payrollRepository,
                           PerformanceReviewRepository performanceReviewRepository,
                           AttendanceRepository attendanceRepository,
                           ExpenseRepository expenseRepository,
                           TrainingRepository trainingRepository,
                           EmployeeTrainingRepository employeeTrainingRepository,
                           NotificationRepository notificationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.payrollRepository = payrollRepository;
        this.performanceReviewRepository = performanceReviewRepository;
        this.attendanceRepository = attendanceRepository;
        this.expenseRepository = expenseRepository;
        this.trainingRepository = trainingRepository;
        this.employeeTrainingRepository = employeeTrainingRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        // 1. Users (one per role + extra employees)
        User adminUser = userRepository.save(new User("admin@hr.com", passwordEncoder.encode("admin123"), "System Admin", Role.ADMIN, "+1-555-0100"));
        User hrUser = userRepository.save(new User("hr@hr.com", passwordEncoder.encode("hr123"), "Sarah Jenkins", Role.HR, "+1-555-0101"));
        User managerUser = userRepository.save(new User("manager@hr.com", passwordEncoder.encode("manager123"), "David Miller", Role.MANAGER, "+1-555-0102"));
        User empUser1 = userRepository.save(new User("employee@hr.com", passwordEncoder.encode("emp123"), "Alice Johnson", Role.EMPLOYEE, "+1-555-0103"));
        User empUser2 = userRepository.save(new User("bob@hr.com", passwordEncoder.encode("emp123"), "Bob Williams", Role.EMPLOYEE, "+1-555-0104"));

        // 2. Departments
        Department engDept = departmentRepository.save(new Department("Engineering", "Software development, architecture, and DevOps"));
        Department hrDept = departmentRepository.save(new Department("Human Resources", "Talent acquisition, employee relations, and payroll"));
        Department salesDept = departmentRepository.save(new Department("Sales & Marketing", "Revenue growth, client acquisition, and branding"));
        Department financeDept = departmentRepository.save(new Department("Finance", "Accounting, budgeting, and financial compliance"));

        // 3. Employees
        Employee hrEmp = createEmployee(hrUser, "EMP-001", "Sarah", "Jenkins", "hr@hr.com", "+1-555-0101",
                LocalDate.of(1988, 4, 12), Gender.FEMALE, "100HR Blvd, Suite 200", hrDept, "HR Director",
                LocalDate.of(2020, 1, 15), EmployeeStatus.ACTIVE, new BigDecimal("8500.00"), "ACCT-9001");

        Employee mgrEmp = createEmployee(managerUser, "EMP-002", "David", "Miller", "manager@hr.com", "+1-555-0102",
                LocalDate.of(1985, 8, 22), Gender.MALE, "200 Tech Park, Austin, TX", engDept, "Engineering Manager",
                LocalDate.of(2019, 6, 1), EmployeeStatus.ACTIVE, new BigDecimal("9500.00"), "ACCT-9002");

        Employee emp1 = createEmployee(empUser1, "EMP-003", "Alice", "Johnson", "employee@hr.com", "+1-555-0103",
                LocalDate.of(1993, 11, 5), Gender.FEMALE, "45 Oak Lane, Austin, TX", engDept, "Senior Software Engineer",
                LocalDate.of(2021, 3, 10), EmployeeStatus.ACTIVE, new BigDecimal("7200.00"), "ACCT-9003");

        Employee emp2 = createEmployee(empUser2, "EMP-004", "Bob", "Williams", "bob@hr.com", "+1-555-0104",
                LocalDate.of(1995, 2, 18), Gender.MALE, "78 Pine St, Austin, TX", salesDept, "Account Executive",
                LocalDate.of(2022, 7, 1), EmployeeStatus.ACTIVE, new BigDecimal("5800.00"), "ACCT-9004");

        engDept.setManager(mgrEmp);
        hrDept.setManager(hrEmp);
        departmentRepository.saveAll(List.of(engDept, hrDept));

        // 4. Leave Balances for current year
        int year = LocalDate.now().getYear();
        for (Employee emp : List.of(hrEmp, mgrEmp, emp1, emp2)) {
            leaveBalanceRepository.save(new LeaveBalance(emp, LeaveType.ANNUAL, 20, 2, year));
            leaveBalanceRepository.save(new LeaveBalance(emp, LeaveType.SICK, 10, 1, year));
            leaveBalanceRepository.save(new LeaveBalance(emp, LeaveType.CASUAL, 7, 0, year));
        }

        // 5. Leave Requests
        LeaveRequest lr1 = new LeaveRequest();
        lr1.setEmployee(emp1);
        lr1.setLeaveType(LeaveType.ANNUAL);
        lr1.setStartDate(LocalDate.now().plusDays(10));
        lr1.setEndDate(LocalDate.now().plusDays(12));
        lr1.setReason("Family vacation");
        lr1.setStatus(LeaveStatus.PENDING);
        leaveRequestRepository.save(lr1);

        LeaveRequest lr2 = new LeaveRequest();
        lr2.setEmployee(emp2);
        lr2.setLeaveType(LeaveType.SICK);
        lr2.setStartDate(LocalDate.now().minusDays(5));
        lr2.setEndDate(LocalDate.now().minusDays(4));
        lr2.setReason("Seasonal flu");
        lr2.setStatus(LeaveStatus.APPROVED);
        lr2.setApprovedBy(hrUser);
        leaveRequestRepository.save(lr2);

        // 6. Payroll Records
        LocalDate start = LocalDate.now().withDayOfMonth(1).minusMonths(1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        for (Employee emp : List.of(hrEmp, mgrEmp, emp1, emp2)) {
            Payroll p = new Payroll();
            p.setEmployee(emp);
            p.setPayPeriodStart(start);
            p.setPayPeriodEnd(end);
            p.setBaseSalary(emp.getSalary());
            p.setBonus(new BigDecimal("500.00"));
            p.setOvertimePay(new BigDecimal("200.00"));
            p.setDeductions(new BigDecimal("150.00"));
            BigDecimal gross = emp.getSalary().add(new BigDecimal("700.00"));
            BigDecimal tax = gross.multiply(new BigDecimal("0.20"));
            p.setTax(tax);
            p.setNetSalary(gross.subtract(new BigDecimal("150.00")).subtract(tax));
            p.setPaymentDate(end);
            p.setStatus(PayrollStatus.PROCESSED);
            p.setPaymentMethod(PaymentMethod.BANK_TRANSFER);
            payrollRepository.save(p);
        }

        // 7. Performance Reviews
        PerformanceReview pr1 = new PerformanceReview();
        pr1.setEmployee(emp1);
        pr1.setReviewer(managerUser);
        pr1.setReviewDate(LocalDate.now().minusDays(15));
        pr1.setRating(5);
        pr1.setStrengths("Exceptional Spring Boot architecture skills and mentoring.");
        pr1.setImprovements("Could delegate more routine tasks.");
        pr1.setOverallScore(4.8);
        pr1.setStatus(ReviewStatus.ACKNOWLEDGED);
        pr1.setReviewPeriod("Q4 " + (year - 1));
        performanceReviewRepository.save(pr1);

        // 8. Attendance
        Attendance att = new Attendance();
        att.setEmployee(emp1);
        att.setDate(LocalDate.now());
        att.setCheckIn(LocalTime.of(9, 2));
        att.setStatus(AttendanceStatus.PRESENT);
        att.setRemarks("On time");
        attendanceRepository.save(att);

        // 9. Expenses
        Expense exp = new Expense();
        exp.setEmployee(emp1);
        exp.setCategory("Travel");
        exp.setDescription("Client site visit airfare");
        exp.setAmount(new BigDecimal("340.50"));
        exp.setDate(LocalDate.now().minusDays(3));
        exp.setStatus(ExpenseStatus.PENDING);
        expenseRepository.save(exp);

        // 10. Trainings
        Training t1 = new Training();
        t1.setName("Spring Boot 3 & Microservices");
        t1.setDescription("Deep dive into Spring Boot 3, Spring Security 6, and cloud-native patterns.");
        t1.setStartDate(LocalDate.now().plusDays(7));
        t1.setEndDate(LocalDate.now().plusDays(9));
        t1.setStatus(TrainingStatus.UPCOMING);
        t1.setTrainer("Dr. James Gosling");
        t1.setCapacity(25);
        trainingRepository.save(t1);

        EmployeeTraining et = new EmployeeTraining();
        et.setEmployee(emp1);
        et.setTraining(t1);
        et.setStatus(EnrollmentStatus.ENROLLED);
        employeeTrainingRepository.save(et);

        // 11. Notifications
        notificationRepository.save(new Notification(empUser1, "Welcome to the HR Management System!", NotificationType.SYSTEM));
        notificationRepository.save(new Notification(hrUser, "1 pending leave request awaits your review.", NotificationType.LEAVE));
        notificationRepository.save(new Notification(adminUser, "System initialized with sample data.", NotificationType.SYSTEM));
    }

    private Employee createEmployee(User user, String empId, String first, String last, String email,
                                    String phone, LocalDate dob, Gender gender, String address,
                                    Department dept, String position, LocalDate joinDate,
                                    EmployeeStatus status, BigDecimal salary, String bankAccount) {
        Employee e = new Employee();
        e.setUser(user);
        e.setEmployeeId(empId);
        e.setFirstName(first);
        e.setLastName(last);
        e.setEmail(email);
        e.setPhone(phone);
        e.setDateOfBirth(dob);
        e.setGender(gender);
        e.setAddress(address);
        e.setDepartment(dept);
        e.setPosition(position);
        e.setJoinDate(joinDate);
        e.setStatus(status);
        e.setSalary(salary);
        e.setBankAccount(bankAccount);
        return employeeRepository.save(e);
    }
}
