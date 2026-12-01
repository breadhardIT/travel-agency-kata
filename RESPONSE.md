# RESPONSE

## Cambio realizado

El puerto `CustomersRepository` (Application) trabaja con `Customer` y los métodos `saveCustomer`, `getCustomerById` y `getCustomerByPassport`. `CustomersJPARepository` trabaja con `CustomerEntity` y los métodos de `JpaRepository` (`save`, `findById`, `findAll`…). Las dos interfaces no encajan y ninguna se puede modificar, así que he aplicado el **patrón Adapter**:

- `CustomersRepositoryJpaAdapter` implementa `CustomersRepository` y delega en `CustomersJPARepository`.
- `CustomerEntityConverter` convierte entre `Customer` y `CustomerEntity`. También rellena `ENROLLMENT_DATE` (hoy) y `ACTIVE` (`false`) cuando vienen vacíos, porque la tabla no los admite nulos y el comando de creación no los informa.
- La búsqueda por pasaporte usa *Query by Example* (`findAll(Example)`), que ya ofrece `JpaRepository`, para no tener que añadir métodos a la interfaz JPA.
- A `CustomerEntity` le he añadido el constructor sin argumentos que Hibernate necesita para leer de la base de datos.
- `CustomersInMemoryRepository` se mantiene, pero solo se activa con el perfil `in-memory`. Así hay una sola implementación del puerto activa y se puede volver a la versión en memoria sin tocar código.

Domain y Application no se han modificado.

## Principios SOLID en el proyecto

- **S (Responsabilidad única):** cada clase tiene un único motivo para cambiar. `CreateCustomerCommand` crea clientes, `GetCustomerQuery` los consulta, el adaptador persiste y los mappers convierten datos.
- **O (Abierto/cerrado):** se ha cambiado de memoria a base de datos añadiendo una clase nueva (el adaptador) sin modificar los casos de uso. Para MongoDB o Excel bastaría con otro adaptador.
- **L (Sustitución de Liskov):** el adaptador JPA y el repositorio en memoria cumplen el mismo contrato, y los casos de uso funcionan igual con cualquiera de los dos. Los tests originales pasan sin cambios.
- **I (Segregación de interfaces):** el puerto solo tiene los tres métodos que usan los casos de uso, en vez de exponer todos los métodos de `JpaRepository`.
- **D (Inversión de dependencias):** los casos de uso dependen de la abstracción `CustomersRepository`, no de JPA. Spring inyecta la implementación por constructor (`@RequiredArgsConstructor`).

## Patrones de diseño observados

- **Adapter:** `CustomersRepositoryJpaAdapter`. La arquitectura hexagonal en general es un sistema de puertos y adaptadores.
- **Builder:** `@Builder` de Lombok en `Customer`, en los comandos y en los DTO.
- **Command:** `CreateCustomerCommand` encapsula la petición y la ejecuta con `handle()`.
- **Repository:** `CustomersRepository` abstrae el acceso a los clientes.
- **Singleton:** los beans de Spring son únicos por defecto (`@Scope("singleton")` en el repositorio en memoria).
- **Proxy:** Spring Data genera en tiempo de ejecución la implementación de `CustomersJPARepository`.
- **DTO:** `PutCustomerDTO` y `GetCustomerDTO` separan la API del dominio.

## Incumplimientos de SOLID detectados

Corregidos en Infrastructure:

- **`CustomersController`:** construía `GetCustomerDTO` dos veces con el mismo código (SRP / repetición). He extraído `CustomerRestMapper`, que además añade el `id` que faltaba en la respuesta. También he tipado las respuestas (`ResponseEntity<GetCustomerDTO>` en vez de `ResponseEntity` sin tipo) y he hecho privada la dependencia.
- **`@PathVariable String customerId`:** no coincidía con `{customer-id}`, así que una petición HTTP real fallaba. El test original no lo detectaba porque llama al método directamente. Corregido con `@PathVariable("customer-id")`.
- **`CustomerEntity`:** `@Data` genera `equals/hashCode` con todos los campos, lo que no es recomendable en entidades JPA. Lo he sustituido por `@Getter/@Setter`.

Detectados en Application. No se corrigen porque el enunciado no permite modificar esa capa:

- **`GetCustomerQuery` hace dos consultas distintas en una clase** y decide con `if` cuál ejecutar (SRP y OCP). Además tiene un error: al buscar por pasaporte llama a `getCustomerByPassport(id)` en lugar de `getCustomerByPassport(passport)`, así que la búsqueda por pasaporte de la API siempre devuelve 204. La solución sería separarla en `GetCustomerByIdQuery` y `GetCustomerByPassportQuery`.
- **El repositorio se pasa como un dato más del builder** de los comandos y consultas, por lo que el controlador debe conocer el puerto para entregárselo. Sería mejor que los casos de uso fueran servicios inyectados por Spring.
- **`GetCustomerQuery` usa `StringUtils` de Spring:** Application depende del framework.

## Tests

`mvn clean verify`: 10 tests en verde. Son los 3 originales, sin cambios; 5 del adaptador contra la base de datos (guardar, valores por defecto, buscar por id y por pasaporte, no encontrado), y 2 HTTP con MockMvc (crear y leer desde la cabecera `Location`, y 204 si no existe).
