
package com.example.demo_examenfinal_2025_2.controller;

import com.example.demo_examenfinal_2025_2.entity.Employee;
import com.example.demo_examenfinal_2025_2.repository.EmployeeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/rh/empleado")
public class EmployeeController {

    final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // 1. LISTAR TODOS
    @GetMapping(value = {"", "/"})
    public List<Employee> listEmpleados() {
        return employeeRepository.findAll();
    }

    // 2. BUSCAR POR ID
    @GetMapping("/{id}")
    public Employee infoEmpleados(
            @PathVariable("id") Integer id) {
        return employeeRepository.findById(id).get();
    }

    // 3. ORDENAR EMPLEADOS
    @GetMapping("/ordenarpor/{ordercolum}")
    public List<Employee> listaEmpleados(
            @PathVariable("ordercolum") String ordercolum) {

        if (ordercolum.equalsIgnoreCase("firstname")) {
            ordercolum = "firstName";
        } else if (ordercolum.equalsIgnoreCase("lastname")) {
            ordercolum = "lastName";
        } else if (ordercolum.equalsIgnoreCase("jobtitle")) {
            ordercolum = "jobID.jobTitle";
        }

        return employeeRepository.findAll(
                Sort.by(Sort.Direction.ASC, ordercolum));
    }

    // 4. REGISTRAR EMPLEADO
    @PostMapping(value = {"", "/"})
    public ResponseEntity<HashMap<String, Object>>
    agregarEmpleado(@RequestBody Employee newEmployee) {

        employeeRepository.save(newEmployee);

        HashMap<String, Object> responseJson =
                new HashMap<>();

        responseJson.put("id", newEmployee.getId());

        return ResponseEntity.ok(responseJson);
    }
}
