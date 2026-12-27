package com.hr.service;

import com.hr.dto.DepartmentDto;
import com.hr.model.Department;
import com.hr.model.Employee;
import com.hr.repository.DepartmentRepository;
import com.hr.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public Department findById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + id));
    }

    @Transactional
    public Department saveFromDto(DepartmentDto dto) {
        Department dept = (dto.getId() != null)
                ? findById(dto.getId())
                : new Department();

        dept.setName(dto.getName());
        dept.setDescription(dto.getDescription());

        if (dto.getManagerId() != null) {
            Employee manager = employeeRepository.findById(dto.getManagerId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid manager ID"));
            dept.setManager(manager);
        } else {
            dept.setManager(null);
        }

        return departmentRepository.save(dept);
    }

    @Transactional
    public void deleteById(Long id) {
        departmentRepository.deleteById(id);
    }

    public DepartmentDto toDto(Department dept) {
        DepartmentDto dto = new DepartmentDto();
        dto.setId(dept.getId());
        dto.setName(dept.getName());
        dto.setDescription(dept.getDescription());
        dto.setManagerId(dept.getManager() != null ? dept.getManager().getId() : null);
        return dto;
    }
}
