package com.hr.controller;

import com.hr.model.Employee;
import com.hr.model.EmployeeTraining;
import com.hr.model.Training;
import com.hr.model.User;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.EmployeeTrainingRepository;
import com.hr.repository.TrainingRepository;
import com.hr.repository.UserRepository;
import com.hr.util.EnrollmentStatus;
import com.hr.util.TrainingStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/trainings")
public class TrainingController {

    private final TrainingRepository trainingRepository;
    private final EmployeeTrainingRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public TrainingController(TrainingRepository trainingRepository,
                              EmployeeTrainingRepository enrollmentRepository,
                              UserRepository userRepository,
                              EmployeeRepository employeeRepository) {
        this.trainingRepository = trainingRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listTrainings(Model model) {
        model.addAttribute("trainings", trainingRepository.findAllByOrderByStartDateDesc());
        return "trainings/list";
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public String createTraining(@RequestParam String name,
                                 @RequestParam String description,
                                 @RequestParam LocalDate startDate,
                                 @RequestParam LocalDate endDate,
                                 @RequestParam String trainer,
                                 @RequestParam int capacity,
                                 RedirectAttributes redirectAttributes) {
        Training t = new Training();
        t.setName(name);
        t.setDescription(description);
        t.setStartDate(startDate);
        t.setEndDate(endDate);
        t.setTrainer(trainer);
        t.setCapacity(capacity);
        t.setStatus(TrainingStatus.UPCOMING);
        trainingRepository.save(t);
        redirectAttributes.addFlashAttribute("successMessage", "Training created!");
        return "redirect:/trainings";
    }

    @PostMapping("/enroll/{id}")
    public String enroll(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        Employee emp = employeeRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException("No employee profile linked."));
        Training training = trainingRepository.findById(id).orElseThrow();

        if (enrollmentRepository.findByEmployeeIdAndTrainingId(emp.getId(), id).isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You are already enrolled in this training.");
            return "redirect:/trainings";
        }
        EmployeeTraining et = new EmployeeTraining();
        et.setEmployee(emp);
        et.setTraining(training);
        et.setStatus(EnrollmentStatus.ENROLLED);
        enrollmentRepository.save(et);
        redirectAttributes.addFlashAttribute("successMessage", "Enrolled in " + training.getName() + "!");
        return "redirect:/trainings";
    }
}
