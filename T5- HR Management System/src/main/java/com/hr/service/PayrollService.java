package com.hr.service;

import com.hr.dto.PayrollDto;
import com.hr.model.Employee;
import com.hr.model.Notification;
import com.hr.model.Payroll;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.NotificationRepository;
import com.hr.repository.PayrollRepository;
import com.hr.util.NotificationType;
import com.hr.util.PayrollStatus;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationRepository notificationRepository;

    @Value("${app.payroll.default-tax-rate:0.20}")
    private BigDecimal defaultTaxRate;

    public PayrollService(PayrollRepository payrollRepository,
                          EmployeeRepository employeeRepository,
                          NotificationRepository notificationRepository) {
        this.payrollRepository = payrollRepository;
        this.employeeRepository = employeeRepository;
        this.notificationRepository = notificationRepository;
    }

    public List<Payroll> findAll() {
        return payrollRepository.findAllByOrderByPayPeriodEndDesc();
    }

    public List<Payroll> findByEmployeeId(Long employeeId) {
        return payrollRepository.findByEmployeeIdOrderByPayPeriodEndDesc(employeeId);
    }

    public Payroll findById(Long id) {
        return payrollRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payroll record not found: " + id));
    }

    public BigDecimal getTotalProcessedPayroll() {
        return payrollRepository.sumProcessedNetSalary();
    }

    @Transactional
    public Payroll generatePayroll(PayrollDto dto) {
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        BigDecimal baseSalary = employee.getSalary();
        BigDecimal bonus = dto.getBonus() != null ? dto.getBonus() : BigDecimal.ZERO;
        BigDecimal overtime = dto.getOvertimePay() != null ? dto.getOvertimePay() : BigDecimal.ZERO;
        BigDecimal deductions = dto.getDeductions() != null ? dto.getDeductions() : BigDecimal.ZERO;

        BigDecimal gross = baseSalary.add(bonus).add(overtime);
        BigDecimal taxRate = defaultTaxRate != null ? defaultTaxRate : new BigDecimal("0.20");
        BigDecimal tax = gross.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netSalary = gross.subtract(deductions).subtract(tax).setScale(2, RoundingMode.HALF_UP);

        Payroll payroll = new Payroll();
        payroll.setEmployee(employee);
        payroll.setPayPeriodStart(dto.getPayPeriodStart());
        payroll.setPayPeriodEnd(dto.getPayPeriodEnd());
        payroll.setBaseSalary(baseSalary);
        payroll.setBonus(bonus);
        payroll.setOvertimePay(overtime);
        payroll.setDeductions(deductions);
        payroll.setTax(tax);
        payroll.setNetSalary(netSalary);
        payroll.setPaymentDate(LocalDate.now());
        payroll.setStatus(PayrollStatus.PROCESSED);
        payroll.setPaymentMethod(dto.getPaymentMethod());

        Payroll saved = payrollRepository.save(payroll);

        if (employee.getUser() != null) {
            notificationRepository.save(new Notification(
                    employee.getUser(),
                    "Your payslip for " + dto.getPayPeriodStart() + " to " + dto.getPayPeriodEnd() + " is ready.",
                    NotificationType.PAYROLL
            ));
        }
        return saved;
    }

    public byte[] generatePayslipPdf(Long payrollId) {
        Payroll p = findById(payrollId);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph("HR MANAGEMENT SYSTEM - OFFICIAL PAYSLIP").setBold().setFontSize(16));
        document.add(new Paragraph("Employee: " + p.getEmployee().getFullName() + " (" + p.getEmployee().getEmployeeId() + ")"));
        document.add(new Paragraph("Position: " + p.getEmployee().getPosition()));
        document.add(new Paragraph("Pay Period: " + p.getPayPeriodStart() + " to " + p.getPayPeriodEnd()));
        document.add(new Paragraph("Payment Date: " + (p.getPaymentDate() != null ? p.getPaymentDate() : "Pending")));
        document.add(new Paragraph(" "));

        Table table = new Table(UnitValue.createPercentArray(new float[]{3, 2})).useAllAvailableWidth();
        table.addHeaderCell("Earnings / Deductions");
        table.addHeaderCell("Amount ($)");

        table.addCell("Base Salary");
        table.addCell(p.getBaseSalary().toPlainString());
        table.addCell("Bonus");
        table.addCell(p.getBonus().toPlainString());
        table.addCell("Overtime Pay");
        table.addCell(p.getOvertimePay().toPlainString());
        table.addCell("Deductions");
        table.addCell("-" + p.getDeductions().toPlainString());
        table.addCell("Tax");
        table.addCell("-" + p.getTax().toPlainString());
        table.addCell("NET SALARY");
        table.addCell(p.getNetSalary().toPlainString());

        document.add(table);
        document.close();
        return baos.toByteArray();
    }
}
