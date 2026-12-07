
package com.example.demo_examenfinal_2025_2;

import com.example.demo_examenfinal_2025_2.entity.Employee;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;

@RestController
public class BuscarController {

    @Autowired
    private ServiceBuscarClient serviceBuscarClient;

    @GetMapping(
            value = "/rh/filtrarempleado/{word}/{order}",
            produces = "application/json"
    )
    public String listarBuscar(
            @PathVariable("word") String item_a,
            @PathVariable("order") String item_b) {

        // 1. Consumir el microservicio
        String listar = serviceBuscarClient.listar();

        // 2. Convertir JSON a lista
        Gson gson = new Gson();

        Type listType =
                new TypeToken<ArrayList<Employee>>() {}.getType();

        ArrayList<Employee> gsonList =
                gson.fromJson(listar, listType);

        // 3. Crear lista de resultados
        ArrayList<Employee> buscarempleado =
                new ArrayList<>();

        // 4. Filtrar empleados
        for (Employee employee : gsonList) {

            String campo = "";

            if (item_b.equalsIgnoreCase("firstname")) {
                campo = employee.getFirstName();

            } else if (item_b.equalsIgnoreCase("lastname")) {
                campo = employee.getLastName();

            } else if (item_b.equalsIgnoreCase("jobtitle")) {
                campo = employee.getJob().getJobTitle();
            }

            if (campo.toLowerCase()
                    .startsWith(item_a.toLowerCase())) {

                buscarempleado.add(employee);
            }
        }

        // 5. Ordenar de forma descendente
        if (item_b.equalsIgnoreCase("firstname")) {

            buscarempleado.sort(
                    Comparator.comparing(
                            Employee::getFirstName).reversed());

        } else if (item_b.equalsIgnoreCase("lastname")) {

            buscarempleado.sort(
                    Comparator.comparing(
                            Employee::getLastName).reversed());

        } else if (item_b.equalsIgnoreCase("jobtitle")) {

            buscarempleado.sort(
                    Comparator.comparing(
                            (Employee e) -> e.getJob().getJobTitle()
                    ).reversed());
        }

        // 6. Convertir resultados a JSON
        return gson.toJson(buscarempleado);
    }
}
