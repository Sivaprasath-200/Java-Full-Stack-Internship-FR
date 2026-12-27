package com.hr.controller;

import com.hr.model.Document;
import com.hr.model.Employee;
import com.hr.model.User;
import com.hr.repository.DocumentRepository;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.UserRepository;
import com.hr.util.Role;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public DocumentController(DocumentRepository documentRepository,
                              UserRepository userRepository,
                              EmployeeRepository employeeRepository) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listDocuments(Authentication auth, Model model) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR) {
            model.addAttribute("documents", documentRepository.findAllByOrderByUploadedAtDesc());
            model.addAttribute("employees", employeeRepository.findAll());
        } else {
            Employee emp = employeeRepository.findByUserId(user.getId()).orElse(null);
            model.addAttribute("documents", emp != null ? documentRepository.findByEmployeeIdOrderByUploadedAtDesc(emp.getId()) : java.util.List.of());
        }
        return "documents/list";
    }

    @PostMapping("/add")
    public String addDocument(@RequestParam Long employeeId,
                              @RequestParam String documentType,
                              @RequestParam String fileName,
                              @RequestParam String fileUrl,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        User uploader = userRepository.findByEmail(auth.getName()).orElseThrow();
        Employee emp = employeeRepository.findById(employeeId).orElseThrow();
        Document doc = new Document();
        doc.setEmployee(emp);
        doc.setDocumentType(documentType);
        doc.setFileName(fileName);
        doc.setFileUrl(fileUrl);
        doc.setUploadedBy(uploader);
        documentRepository.save(doc);
        redirectAttributes.addFlashAttribute("successMessage", "Document added!");
        return "redirect:/documents";
    }
}
