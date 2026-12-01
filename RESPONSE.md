# RESPONSE

## 1. ¿Qué patrón hace falta para que `CustomersRepository` encaje con `CustomersJPARepository`?

**Patrón Adapter (estructural).**

- La capa de aplicación espera un `CustomersRepository` (métodos `saveCustomer`, `getCustomerById`, `getCustomerByPassport` que trabajan con `Customer`).
- Spring Data nos da `CustomersJPARepository` (métodos `save`, `findById`... que trabajan con `CustomerEntity`).
- Las dos interfaces no encajan, así que se crea `CustomersJPARepositoryAdapter`, que **implementa** `CustomersRepository` y por dentro **usa** `CustomersJPARepository`, traduciendo `Customer` <-> `CustomerEntity` con `CustomerEntityMapper`.

Así ni la capa Application ni la capa Domain se han tocado: solo se ha añadido una pieza nueva en Infrastructure.

## 2. Principios SOLID que se usan en el proyecto

### S - Single Responsibility (Responsabilidad Única)
Cada clase tiene una sola razón para cambiar.
- `CreateCustomerCommand` solo crea clientes; `GetCustomerQuery` solo los consulta.
- Los DTOs (`PutCustomerDTO`, `GetCustomerDTO`) solo transportan datos de la API.
- `CustomerEntity` solo representa la tabla de la base de datos.
- (Añadido en esta tarea) `CustomerEntityMapper` y `CustomerDTOMapper` solo se encargan de convertir objetos.

### O - Open/Closed (Abierto/Cerrado)
El sistema está abierto a extensión pero cerrado a modificación.
- Para cambiar de base de datos (memoria -> PostgreSQL) **no se ha modificado** ningún comando ni consulta: se ha **añadido** una nueva implementación de `CustomersRepository` (`CustomersJPARepositoryAdapter`). Si mañana se cambia a MongoDB o a Excel, se añadiría otro adaptador.

### L - Liskov Substitution (Sustitución de Liskov)
Cualquier implementación de una interfaz se puede usar en lugar de otra sin romper nada.
- `CustomersInMemoryRepository` y `CustomersJPARepositoryAdapter` implementan `CustomersRepository` y se pueden intercambiar: los comandos, las consultas y los tests funcionan igual con cualquiera de las dos.

### I - Interface Segregation (Segregación de Interfaces)
Las interfaces son pequeñas y concretas.
- `CustomersRepository` solo tiene los 3 métodos que la aplicación necesita, no decenas de métodos genéricos como `JpaRepository`.

### D - Dependency Inversion (Inversión de Dependencias)
Las capas de alto nivel dependen de abstracciones, no de implementaciones concretas.
- `CreateCustomerCommand`, `GetCustomerQuery` y `CustomersController` dependen de la interfaz `CustomersRepository` (el puerto), no de una base de datos concreta.
- Spring inyecta la implementación (inyección de dependencias por constructor con `@RequiredArgsConstructor`).

## 3. Patrones de diseño observados

| Patrón | Tipo | Dónde | Explicación |
|---|---|---|---|
| **Builder** | Creacional | `Customer`, `CustomerEntity`, DTOs, `CreateCustomerCommand`, `GetCustomerQuery` (`@Builder` de Lombok) | Permite construir objetos paso a paso: `Customer.builder().name("Pepe").build()` |
| **Singleton** | Creacional | Beans de Spring (`@Repository`, `@RestController`, `@Component`). `CustomersInMemoryRepository` lo indica explícitamente con `@Scope("singleton")` | Spring crea una única instancia de cada bean y la comparte |
| **Adapter** | Estructural | `CustomersJPARepositoryAdapter` (añadido en esta tarea) | Hace encajar `CustomersRepository` con `CustomersJPARepository` |
| **Command** | Comportamiento | `CreateCustomerCommand` con su método `handle()` | Encapsula una petición (crear un cliente) en un objeto que se ejecuta con `handle()` |
| **CQRS** (Command Query Responsibility Segregation) | Arquitectura | Paquetes `command` y `query` | Separa las operaciones que modifican (commands) de las que leen (queries) |
| **Repository** | Arquitectura / DDD | `CustomersRepository` y sus implementaciones | Oculta cómo y dónde se guardan los datos |
| **DTO** (Data Transfer Object) | Arquitectura | `PutCustomerDTO`, `GetCustomerDTO` | Objetos que solo sirven para transportar datos por la API |
| **Ports & Adapters** (Arquitectura hexagonal) | Arquitectura | Todo el proyecto | `CustomersRepository` es el puerto, los repositorios y el controlador son adaptadores |
| **Proxy** | Estructural | `CustomersJPARepository` y `@Transactional` | Spring genera en tiempo de ejecución un proxy que implementa la interfaz y gestiona las transacciones |

## 4. Violaciones de SOLID encontradas

### Corregidas (capa Infrastructure)
- **`CustomersController` (SRP / código duplicado):** la conversión de `Customer` a `GetCustomerDTO` estaba copiada dos veces dentro del controlador. Se ha sacado a la clase `CustomerDTOMapper`. Ahora el controlador solo recibe peticiones HTTP y delega.

### Detectadas pero NO corregidas (capa Application, que la kata no permite modificar)
- **`GetCustomerQuery` (fallo):** cuando se busca por pasaporte se llama a `customersRepository.getCustomerByPassport(id)` en lugar de `getCustomerByPassport(passport)`. Por eso `GET /customers?passport-number=...` siempre devuelve 204. El adaptador sí funciona bien (lo comprueba el test `CustomersJPARepositoryAdapterTests`).
- **`GetCustomerQuery` (OCP):** decide el tipo de búsqueda con `if`s según qué campo viene relleno. Si se añade un nuevo criterio de búsqueda hay que modificar la clase. Sería mejor tener una consulta por criterio (`GetCustomerByIdQuery`, `GetCustomerByPassportQuery`).
- **`CreateCustomerCommand` y `GetCustomerQuery` (SRP):** mezclan los datos de la petición con el repositorio necesario para ejecutarla. Lo habitual es separar el comando (solo datos) de su manejador (`Handler`, que recibe el repositorio).
- **`CustomersRepository.getCustomerByPassport(String id)`:** el parámetro se llama `id` pero es un pasaporte, lo que confunde (y probablemente causó el fallo anterior).
