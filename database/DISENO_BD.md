# Diseño de la Base de Datos — SiReSe

Base de datos relacional en **MySQL** para el Sistema de Registro de Aspirantes.

## Modelo entidad-relación

```
+-------------+        1     N     +---------------+
|  carreras   |-------------------<|  aspirantes   |
+-------------+                    +---------------+
| id (PK)     |                    | id (PK)       |
| nombre      |                    | nombre        |
| semestres   |                    | telefono      |
| observac.   |                    | email (UQ)    |
+-------------+                    | matricula     |
                                   | carrera_id(FK)|
+----------------+                 | fecha_registro|
| administradores|                 +---------------+
+----------------+
| id (PK)        |
| usuario (UQ)   |
| password       |
| nombre         |
+----------------+
```

Una **carrera** puede tener muchos **aspirantes** (relación 1:N).
`aspirantes.carrera_id` es clave foránea hacia `carreras.id`.
`administradores` es independiente y se usa para el inicio de sesión del administrador.

## Diccionario de datos

### Tabla `administradores`
| Columna  | Tipo         | Restricciones            | Descripción                         |
|----------|--------------|--------------------------|-------------------------------------|
| id       | BIGINT       | PK, AUTO_INCREMENT       | Identificador                       |
| usuario  | VARCHAR(60)  | NOT NULL, UNIQUE         | Nombre de usuario del administrador |
| password | VARCHAR(120) | NOT NULL                 | Contraseña                          |
| nombre   | VARCHAR(120) | NULL                     | Nombre para mostrar                 |

### Tabla `carreras`
| Columna       | Tipo         | Restricciones      | Descripción                  |
|---------------|--------------|--------------------|------------------------------|
| id            | BIGINT       | PK, AUTO_INCREMENT | Identificador                |
| nombre        | VARCHAR(120) | NOT NULL           | Nombre de la carrera         |
| semestres     | INT          | NOT NULL, >= 1     | Número de semestres          |
| observaciones | VARCHAR(500) | NULL               | Observaciones                |

### Tabla `aspirantes`
| Columna        | Tipo         | Restricciones                         | Descripción                       |
|----------------|--------------|---------------------------------------|-----------------------------------|
| id             | BIGINT       | PK, AUTO_INCREMENT                    | Identificador                     |
| nombre         | VARCHAR(150) | NOT NULL                             | Nombre completo                   |
| telefono       | VARCHAR(10)  | NOT NULL, 10 dígitos                  | Teléfono                          |
| email          | VARCHAR(150) | NOT NULL, UNIQUE                      | Correo (no se permite repetido)   |
| matricula      | VARCHAR(30)  | NULL                                  | Matrícula generada (constancia)   |
| carrera_id     | BIGINT       | FK -> carreras(id)                    | Carrera seleccionada              |
| fecha_registro | DATETIME     | NULL                                  | Fecha/hora del registro           |

## Notas
- Motor **InnoDB**, codificación **utf8mb4**.
- La aplicación crea/actualiza el esquema automáticamente con
  `spring.jpa.hibernate.ddl-auto=update`. El script [`proyectofinal.sql`](proyectofinal.sql)
  permite crearlo manualmente y contiene datos de ejemplo.
