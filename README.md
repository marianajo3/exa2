Vamos a repasar **todos los archivos que hemos modificado durante el examen práctico 2026-1**, qué cambiamos, por qué lo hicimos y qué debes saber para mañana.

En los tres proyectos del examen hemos modificado **7 archivos principales**, sin contar el Eureka Server que ya habíamos creado anteriormente.

# **1. Arquitectura que hemos implementado**

**Usuario**

**API Gateway — 8080**

Recibe y redirige las solicitudes

**Service_Listar**

8074

Consulta, registra y ordena empleados.

**MySQL**

**Service_Buscar**

8044

Filtra y ordena descendentemente.

**OpenFeign**

Consume Service_Listar

Registro y descubrimiento

**Eureka Server — 8761**

Directorio de microservicios

# **2. Resumen de archivos modificados**

&#x20;**Service_Listar**

&#x20;application.yml

&#x20;EmployeeController.java

&#x20;**Service_Buscar**

&#x20;application.yml

&#x20;ServiceBuscarClient.java

&#x20;BuscarController.java

&#x20;**API Gateway**

&#x20;pom.xml

&#x20;application.yml

# **3. Service_Listar**

2 archivos modificados

Este proyecto es el único de los tres microservicios del examen que consulta directamente la base de datos.

## **Archivo 1: application.yml**

Configuramos el nombre, puerto, base de datos y conexión con Eureka.

```
spring:
  application:
    name: service-employee-hr
  datasource:
    url: jdbc:mysql://localhost:3306/hr
    username: root
    password: "TU_CONTRASEÑA"
  jpa:
    hibernate:
      naming:
        physical-strategy:
          org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl

server:
  port: 8074

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
```

| Instrucción         | ¿Para qué sirve?                                 |
| ------------------- | ------------------------------------------------ |
| `application.name`  | Nombre con el que Eureka identifica al servicio. |
| `datasource.url`    | Dirección de la base de datos.                   |
| `username`          | Usuario de MySQL.                                |
| `password`          | Contraseña de MySQL.                             |
| `physical-strategy` | Mantiene los nombres físicos según el mapeo.     |
| `server.port`       | Puerto del microservicio.                        |
| `defaultZone`       | Dirección de Eureka.                             |

**Para el examen:** si cambia el nombre del microservicio, el puerto o la base de datos, debes modificar estos valores.

## **Archivo 2: EmployeeController.java**

Aquí implementamos las cuatro operaciones solicitadas por el profesor.

### **A. Declarar el controlador**

```
@RestController
@RequestMapping("/rh/empleado")
public class EmployeeController {

    final EmployeeRepository employeeRepository;

    public EmployeeController(
            EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }
```

¿Qué significa cada cosa?

- `@RestController`: indica que esta clase recibe solicitudes REST.
- `@RequestMapping`: establece la ruta base de las operaciones.
- `EmployeeRepository`: permite comunicarnos con la base de datos.
- El constructor permite que Spring nos proporcione el repositorio.

### **B. Listar todos los empleados**

```
@GetMapping(value = {"", "/"})
public List<Employee> listEmpleados() {
    return employeeRepository.findAll();
}
```

**GET /rh/empleado/**

`listEmpleados()employeeRepository.findAll()`Devuelve todos los empleados.

Lo importante es `findAll()`, porque queremos recuperar todos los registros.

### **C. Buscar empleado por ID**

```
@GetMapping("/{id}")
public Employee infoEmpleados(
        @PathVariable("id") Integer id) {

    return employeeRepository.findById(id).get();
}
```

Prueba cambiando el ID

201105150

`/rh/empleado/201Integer id = 201findById(201).get()`

`@PathVariable` extrae un valor de la URL.

`findById(id)` busca el registro y devuelve un `Optional`. Con `.get()` recuperamos el empleado, suponiendo que existe.

### **D. Ordenar empleados**

```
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
```

Primero identificamos el campo por el cual el usuario quiere ordenar. Después ejecutamos la consulta ordenada.

Selecciona el campo

Nombre

Apellido

Cargo

Solicitud recibida`/rh/empleado/ordenarpor/firstname`

Convertimos al atributo de la entidad`ordercolum = "firstName";`

Consulta ordenada

`findAll(`\
`    Sort.by(Sort.Direction.ASC, ordercolum)`\
`);`

Recuerda que `ASC` significa ascendente y `DESC` descendente.

No debes escribir `"ordercolum"` entre comillas en `Sort.by`, porque necesitamos el valor de la variable.

### **E. Registrar empleado**

```
@PostMapping(value = {"", "/"})
public ResponseEntity<HashMap<String, Object>>
agregarEmpleado(@RequestBody Employee newEmployee) {

    employeeRepository.save(newEmployee);

    HashMap<String, Object> responseJson =
            new HashMap<>();

    responseJson.put("id", newEmployee.getId());

    return ResponseEntity.ok(responseJson);
}
```

1\. Recibimos un JSON

```
{
    "id": 210,
    "firstName": "Jean",
    "lastName": "Picard"
}
```

2\. Convertimos el JSON a un objeto Employee`@RequestBody Employee newEmployee`

3\. Guardamos en la base de datos`employeeRepository.save(newEmployee)`

4\. Construimos la respuesta`responseJson.put("id", newEmployee.getId())`

5\. Enviamos HTTP 200

200 OK

`{"id": 210}`

Este JSON de la explicación está abreviado; para registrar realmente al empleado utilizamos el JSON completo con los campos requeridos por la base de datos.

**Aquí debes recordar la diferencia entre&#x20;**`save`**,&#x20;**`add`**&#x20;y&#x20;**`put`**.**

| Método   | Dónde se utiliza              |
| -------- | ----------------------------- |
| `save()` | Repositorio de base de datos. |
| `add()`  | Lista de objetos.             |
| `put()`  | HashMap.                      |
| `ok()`   | Respuesta HTTP 200.           |

# **4. Service_Buscar**

3 archivos modificados

Este microservicio no consulta directamente MySQL. Consume el microservicio anterior y procesa los datos.

## **Archivo 3: application.yml**

```
spring:
  application:
    name: service-buscar-hr

server:
  port: 8044

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
```

Esta es la parte esencial de la configuración que utilizamos.

La diferencia con Service_Listar es que aquí no tenemos `datasource`, usuario ni contraseña de MySQL.

## **Archivo 4: ServiceBuscarClient.java**

Implementamos la interfaz OpenFeign.

```
package com.example.demo_examenfinal_2025_2;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "service-employee-hr")
public interface ServiceBuscarClient {

    @GetMapping("/rh/empleado/")
    String listar();
}
```

**Service_Buscar**

`serviceBuscarClient.listar()`

Feign localiza el destino mediante Eureka`service-employee-hr`

**Service_Listar**

`GET /rh/empleado/`

Devuelve el JSON de empleados

Lo más importante es que en `@FeignClient` ponemos el nombre del microservicio **destino**.

No ponemos el nombre de Service_Buscar, porque estaríamos intentando consumir nuestro propio servicio.

## **Archivo 5: BuscarController.java**

Este fue el archivo más largo de nuestra implementación. Vamos a dividirlo en seis partes.

### **Parte 1. Declarar el controlador y recibir parámetros**

```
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
```

Si recibimos:

```
/rh/filtrarempleado/B/firstname
```

Entonces:

| Variable | Valor     |
| -------- | --------- |
| `item_a` | B         |
| `item_b` | firstname |

`@Autowired` permite que Spring inyecte nuestro cliente Feign.

### **Parte 2. Consumir Service_Listar**

```
String listar = serviceBuscarClient.listar();
```

Aquí obtenemos todos los empleados en formato JSON.

### **Parte 3. Convertir JSON a objetos Java**

```
Gson gson = new Gson();

Type listType =
    new TypeToken<ArrayList<Employee>>() {}.getType();

ArrayList<Employee> gsonList =
    gson.fromJson(listar, listType);
```

ANTES: String JSON

```
[
    {"firstName": "Bruce"},
    {"firstName": "Britney"},
    {"firstName": "Steven"}
]
```

`gson.fromJson()`

DESPUÉS: ArrayList de objetos Employee

Bruce

Employee

Britney

Employee

Steven

Employee

`fromJson()` permite convertir texto JSON en objetos que podemos manipular en Java.

### **Parte 4. Filtrar los empleados**

```
ArrayList<Employee> buscarempleado =
    new ArrayList<>();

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
```

### **Simulador de filtrado**

BSDb

Lista original

Bruce

Britney

Steven

Sarah

David

Daniel

`campo.toLowerCase().startsWith("b")`Empleados agregados a buscarempleado

Bruce

Britney

Las instrucciones importantes son:

| Instrucción              | Función                          |
| ------------------------ | -------------------------------- |
| `getFirstName()`         | Obtiene el nombre.               |
| `getLastName()`          | Obtiene el apellido.             |
| `getJob().getJobTitle()` | Obtiene el cargo.                |
| `toLowerCase()`          | Convierte a minúsculas.          |
| `startsWith()`           | Comprueba cómo empieza el texto. |
| `add()`                  | Agrega el empleado a la lista.   |

### **Parte 5. Ordenar descendentemente**

```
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
```

### **Simulador de ordenamiento**

AscendenteDescendente

`buscarempleado.sort(`\
`    Comparator.comparing(`\
`        Employee::getFirstName`\
`    )`\
`);`

1\.

**Andrew**

2\.

**Britney**

3\.

**Bruce**

4\.

**Daniel**

5\.

**Steven**

En Service_Listar utilizamos `Sort.by()` porque ordenamos mediante el repositorio.

En Service_Buscar utilizamos `Comparator.comparing()` porque ya tenemos una lista de objetos Java en memoria.

### **Parte 6. Devolver el JSON**

```
return gson.toJson(buscarempleado);
```

Con esto terminamos el controlador.

**fromJson()**

`JSONArrayList`Deserialización

**toJson()**

`ArrayListJSON`Serialización

### **Archivo que NO modificamos: EFBuscar20252Application.java**

El profesor ya había colocado:

```
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
```

Pero debes saber para qué sirven estas anotaciones.

| Anotación                | Función                                  |
| ------------------------ | ---------------------------------------- |
| `@SpringBootApplication` | Configura e inicia Spring Boot.          |
| `@EnableDiscoveryClient` | Habilita el descubrimiento de servicios. |
| `@EnableFeignClients`    | Habilita las interfaces Feign.           |

# **5. API Gateway**

2 archivos modificados

Aquí no implementamos controladores Java. Trabajamos principalmente con dependencias y rutas YAML.

## **Archivo 6: pom.xml**

Agregamos tres dependencias:

```
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway-server-webmvc</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-loadbalancer</artifactId>
</dependency>
```

| Dependencia     | Función                                     |
| --------------- | ------------------------------------------- |
| Gateway Web MVC | Gestiona solicitudes HTTP y rutas.          |
| Eureka Client   | Descubre los microservicios.                |
| LoadBalancer    | Permite resolver destinos mediante `lb://`. |

### **El error que tuvimos hoy**

Colocamos inicialmente las dependencias en el lugar incorrecto.

&#x20;Incorrecto

```
<dependencyManagement>
  <dependencies>
    <!-- Gateway -->
    <!-- Eureka -->
  </dependencies>
</dependencyManagement>
```

&#x20;Correcto

```
<dependencies>
  <!-- Gateway -->
  <!-- Eureka -->
  <!-- LoadBalancer -->
</dependencies>
```

Por ese motivo, Maven compilaba, pero el servidor web no se iniciaba. Después de corregirlo funcionó.

Este error es importante para mañana: **BUILD SUCCESS no significa necesariamente que el microservicio esté funcionando.**

## **Archivo 7: application.yml**

Primero configuramos el nombre y puerto:

```
server:
  port: 8080

spring:
  application:
    name: api-gateway
  cloud:
    gateway:
      server:
        webmvc:
          routes:
```

Dentro de `routes` colocamos las cinco reglas.

### **Ruta 1: Listar empleados**

```
- id: listar-empleados
  uri: lb://service-employee-hr
  predicates:
    - Path=/api/employee/
    - Method=GET
  filters:
    - SetPath=/rh/empleado/
```

### **Ruta 2: Registrar empleados**

```
- id: registrar-empleado
  uri: lb://service-employee-hr
  predicates:
    - Path=/api/employee
    - Method=POST
  filters:
    - SetPath=/rh/empleado
```

### **Ruta 3: Buscar por ID**

```
- id: buscar-por-id
  uri: lb://service-employee-hr
  predicates:
    - Path=/api/employee/{id}
    - Method=GET
  filters:
    - StripPrefix=2
    - PrefixPath=/rh/empleado
```

### **Ruta 4: Ordenar empleados**

```
- id: ordenar-empleados
  uri: lb://service-employee-hr
  predicates:
    - Path=/api/employee_plus/list_orderby/{column}
    - Method=GET
  filters:
    - StripPrefix=3
    - PrefixPath=/rh/empleado/ordenarpor
```

### **Ruta 5: Filtrar empleados**

```
- id: filtrar-empleados
  uri: lb://service-buscar-hr
  predicates:
    - Path=/api/employee_plus/filter_word_and_orderby/{letra}/{orderby}
    - Method=GET
  filters:
    - StripPrefix=3
    - PrefixPath=/rh/filtrarempleado
```

También configuramos la conexión con Eureka al final del YAML.

### **¿Cómo entender los filtros?**

### **Simulador de Gateway**

Ruta recibida

~~/api~~

~~/employee_plus~~

~~/filter_word_and_orderby~~

/B

/firstname

StripPrefix: segmentos que eliminamos

01234

`/B/firstname`PrefixPath: ruta que agregamos

/rh/empleado

/rh/empleado/ordenarpor

/rh/filtrarempleado

Ruta interna resultante

/rh/filtrarempleado/B/firstname

&#x20;Ruta correcta

| Elemento      | Función                                            |
| ------------- | -------------------------------------------------- |
| `id`          | Nombre único de la regla.                          |
| `uri`         | Microservicio destino.                             |
| `predicates`  | Condiciones que deben cumplirse.                   |
| `Path`        | Comprueba la ruta solicitada.                      |
| `Method`      | Comprueba el método HTTP.                          |
| `filters`     | Modifica la solicitud.                             |
| `StripPrefix` | Elimina segmentos.                                 |
| `PrefixPath`  | Agrega un prefijo.                                 |
| `SetPath`     | Establece una nueva ruta.                          |
| `RewritePath` | Reescribe una ruta mediante expresiones regulares. |

En nuestra solución utilizamos `SetPath`, `StripPrefix` y `PrefixPath`. Estudiamos `RewritePath`, pero no fue necesario utilizarlo.

# **6. ¿Qué archivos no modificamos?**

El profesor ya nos proporcionó estos archivos y no fue necesario cambiar sus implementaciones.

| Archivo                              | Función                                   |
| ------------------------------------ | ----------------------------------------- |
| `Employee.java`                      | Entidad que representa a un empleado.     |
| `Job.java`                           | Entidad u objeto que representa un cargo. |
| `EmployeeRepository.java`            | Repositorio para consultar MySQL.         |
| `EFBuscar20252Application.java`      | Inicia Service_Buscar.                    |
| `FcGatewayApplication.java`          | Inicia API Gateway.                       |
| Clases principales de Service_Listar | Inician el microservicio.                 |

Importamos también el SQL del profesor, pero no necesitamos modificar su código para resolver el examen.

# **7. Resumen de comandos para mañana**

Esta es la tabla que más te interesa tener a mano durante la parte práctica.

| Si el profesor solicita...     | Utiliza...               |
| ------------------------------ | ------------------------ |
| Declarar controlador           | `@RestController`        |
| Definir ruta base              | `@RequestMapping`        |
| Consultar datos                | `@GetMapping`            |
| Registrar datos                | `@PostMapping`           |
| Recibir parámetro URL          | `@PathVariable`          |
| Recibir JSON                   | `@RequestBody`           |
| Inyectar dependencia           | `@Autowired`             |
| Listar registros               | `findAll()`              |
| Buscar por ID                  | `findById(id).get()`     |
| Guardar registro               | `save()`                 |
| Ordenar desde BD               | `Sort.by()`              |
| Orden ascendente               | `ASC`                    |
| Habilitar Feign                | `@EnableFeignClients`    |
| Declarar cliente Feign         | `@FeignClient`           |
| JSON a objetos                 | `fromJson()`             |
| Objetos a JSON                 | `toJson()`               |
| Filtrar por inicio             | `startsWith()`           |
| Ignorar mayúsculas al comparar | `equalsIgnoreCase()`     |
| Convertir a minúsculas         | `toLowerCase()`          |
| Agregar a lista                | `add()`                  |
| Agregar a HashMap              | `put()`                  |
| Ordenar lista                  | `Comparator.comparing()` |
| Invertir orden                 | `reversed()`             |
| Devolver HTTP 200              | `ResponseEntity.ok()`    |

# **8. Orden para resolver el examen de mañana**

**Checklist para el examen**

0/12

Iniciar Eureka Server.

Importar la base de datos SQL.

Configurar application.yml de Service_Listar.

Completar EmployeeController.java.

Ejecutar y probar Service_Listar.

Configurar application.yml de Service_Buscar.

Completar ServiceBuscarClient.java.

Completar BuscarController.java.

Ejecutar y probar Service_Buscar.

Agregar dependencias al pom.xml del Gateway.

Configurar las rutas del Gateway en application.yml.

Ejecutar y probar todas las operaciones mediante Gateway.

Copiar checklist

## **¿Qué tan preparados estamos?**

Hemos trabajado todos los componentes del examen práctico anterior y, según tus confirmaciones, los cuatro proyectos están ejecutándose y las ocho pruebas GET del Gateway funcionan. La última prueba POST mediante Gateway todavía no tengo confirmación de que la hayas realizado.

La solución incluye algunas adaptaciones respecto al código incompleto del profesor, especialmente en el filtrado, ordenamiento y uso de `SetPath`.

Para mañana, no necesitas memorizar los siete archivos completos. **Necesitas reconocer qué archivo debes modificar dependiendo de lo que te solicite el examen.** Además, podrás consultar los materiales de clase durante la parte práctica.
Esta pregunta es clave para el examen. En Java hay nombres que puedes inventar, otros que deben coincidir entre archivos y otros que son instrucciones propias de Spring que no puedes cambiar.

Vamos a separarlos en tres grupos.

1. Nombres que puedes inventar

Siempre que mantengas la coherencia en el código, puedes elegir estos nombres.

Ejemplo de nuestro código	Puedes cambiarlo por
ServiceBuscarClient	EmpleadoClient
listar()	obtenerEmpleados()
gsonList	listaOriginal
buscarempleado	listaFiltrada
item_a	letra
item_b	orden
responseJson	respuesta
newEmployee	empleadoNuevo
EmployeeController	EmpleadoController
id: filtrar-empleados del Gateway	id: ruta-5

Por ejemplo, estos dos códigos hacen lo mismo:

String listar = serviceBuscarClient.listar();
String datos = serviceBuscarClient.listar();

Solamente hemos cambiado el nombre de una variable.

Eso sí, si cambias el nombre de una clase o interfaz pública, también debe coincidir con el nombre de su archivo .java.

2. Nombres que obligatoriamente deben coincidir

Esta es la parte más importante.

A. Nombre del microservicio

Service_Listar → application.yml

spring:
  application:
    name: service-employee-hr

Mismo nombre

Service_Buscar → ServiceBuscarClient.java

@FeignClient(name = "service-employee-hr")

Mismo nombre

API Gateway → application.yml

uri: lb://service-employee-hr

Si el profesor cambia el nombre del servicio, debes revisar estos tres lugares.

B. Rutas de los endpoints

Service_Listar — EmployeeController.java

@RequestMapping("/rh/empleado")
@GetMapping("/")

Ruta completa: /rh/empleado/

Service_Buscar — ServiceBuscarClient.java

@GetMapping("/rh/empleado/")
String listar();

API Gateway — application.yml

filters:
  - SetPath=/rh/empleado/

Feign y Gateway deben apuntar a la ruta que realmente existe en el controlador.

C. Parámetros de la URL

Mira los colores:

@GetMapping(”/buscar/{id}”)

public Employee buscar(

@PathVariable(“id”) Integer codigo) {

return repository.findById(codigo).get();

}

Los nombres verdes deben coincidir.

Los nombres naranjas deben coincidir.

Fíjate que id y codigo pueden ser diferentes. Lo importante es que cada uno coincida donde corresponde.

D. Métodos de OpenFeign

ServiceBuscarClient.java

String listar();

BuscarController.java

String datos = serviceBuscarClient.listar();

Si cambias listar() por obtener(), debes cambiarlo en ambos archivos.

E. Atributos de las entidades

Si el profesor te entrega Employee.java con:

private String firstName;
public String getFirstName() {
    return firstName;
}

Debes utilizar los nombres que realmente existen.

employee.getFirstName();
Sort.by(Sort.Direction.ASC, "firstName");

No puedes inventarte getNombre() si ese método no existe en la entidad.

3. Instrucciones que NO puedes cambiar

Son comandos de Java, Spring, JPA o Gson.

Instrucción	Función
@RestController	Declarar controlador.
@GetMapping	Recibir GET.
@PostMapping	Recibir POST.
@PathVariable	Recibir parámetro URL.
@RequestBody	Recibir JSON.
@FeignClient	Declarar cliente Feign.
@EnableFeignClients	Habilitar Feign.
findAll()	Consultar todos.
findById()	Buscar por ID.
save()	Guardar en BD.
fromJson()	JSON a objeto.
toJson()	Objeto a JSON.
add()	Agregar a una lista.
put()	Agregar a un HashMap.
reversed()	Invertir el orden.
StripPrefix	Eliminar segmentos.
PrefixPath	Agregar prefijo.
Path	Comprobar la ruta.
Method	Comprobar el método HTTP.

4. Simulador para entenderlo

Imagina que en el examen de hoy el profesor cambia el nombre del microservicio. Mira qué archivos deben actualizarse.

Nombre del microservicio

Service_Listar — application.yml

spring: application: name: service-employee-hr

Service_Buscar — ServiceBuscarClient.java

@FeignClient(name = "service-employee-hr")

API Gateway — application.yml

uri: lb://service-employee-hr

Prueba escribir service-productos y observa cómo cambian los tres archivos.

5. Resumen para memorizar antes del examen

Elemento	Regla
Variables Java	Puedes elegirlas.
Nombres de métodos propios	Puedes elegirlos.
Nombres de clases propias	Puedes elegirlos.
ID de las rutas Gateway	Puedes elegirlo, debe ser único.
Nombre del microservicio	Debe coincidir en YAML, Feign y Gateway.
Endpoints	Deben coincidir entre quien ofrece y quien consume.
Nombre de la base de datos	Debe coincidir con MySQL.
Atributos y getters	Deben existir en la entidad.
Puertos	Deben respetar el enunciado y no entrar en conflicto.
Comandos de Spring y Java	No se inventan.

Mi recomendación para hoy: cuando copies código de tu repositorio, presta especial atención a los nombres de los microservicios, las rutas y los atributos de las entidades. Esas son las tres cosas que más probablemente tendrás que adaptar al nuevo examen.
