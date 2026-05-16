
package com.example.schedule.config;

import com.example.schedule.entity.Employee;
import com.example.schedule.entity.Role;
import com.example.schedule.entity.User;
import com.example.schedule.repository.EmployeeRepository;
import com.example.schedule.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("创建管理员账户: admin");
        }
        
        // 为所有员工创建登录账户
        List<Employee> employees = employeeRepository.findAll();
        for (Employee emp : employees) {
            String username = emp.getEmployeeNo(); // 使用员工工号作为用户名
            User existing = userRepository.findByUsername(username).orElse(null);
            
            if (existing == null) {
                User user = User.builder()
                        .username(username)
                        .passwordHash(passwordEncoder.encode("employee123"))
                        .role(Role.EMPLOYEE)
                        .employeeId(emp.getId())
                        .build();
                userRepository.save(user);
                log.info("创建员工账户: username={}, employeeId={}, employeeName={}", username, emp.getId(), emp.getName());
            } else if (existing.getEmployeeId() == null) {
                existing.setEmployeeId(emp.getId());
                userRepository.save(existing);
                log.info("更新员工账户: username={}, 设置employeeId={}", username, emp.getId());
            }
        }
        
        // 兼容旧的 employee 用户名
        User oldEmployee = userRepository.findByUsername("employee").orElse(null);
        if (oldEmployee != null) {
            oldEmployee.setEmployeeId(1L);
            userRepository.save(oldEmployee);
            log.info("更新旧员工账户: employee -> employeeId=1");
        }
    }
}
