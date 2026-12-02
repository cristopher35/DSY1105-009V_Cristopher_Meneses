# Microservicios CIMUCM

| Servicio | Puerto | Base de datos | Endpoints |
|---|---|---|---|
| `proyectos-service` | 8081 | H2 archivo `./data/proyectos-servicedb` | `/api/proyectos` |
| `contactos-service` | 8082 | H2 archivo `./data/contactos-servicedb` | `/api/contactos` |

Requisitos: JDK 17 y Maven.

```bash
cd proyectos-service && mvn spring-boot:run
cd contactos-service && mvn spring-boot:run
```

Consola H2: `http://localhost:8081/h2-console` · JDBC URL `jdbc:h2:file:./data/proyectos-servicedb` · usuario `sa` · sin clave.
(Para contactos: puerto 8082 y `jdbc:h2:file:./data/contactos-servicedb`).

Pruebas rápidas:

```bash
curl http://localhost:8081/api/proyectos
curl -X POST http://localhost:8082/api/contactos -H "Content-Type: application/json" \
  -d '{"nombre":"Ana Perez","email":"ana@uc.cl","mensaje":"Quiero colaborar en un proyecto"}'
```
