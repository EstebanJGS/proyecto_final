# SiReSe — Sistema de Registro de Aspirantes

**Proyecto Final** — Tecnologías para el Desarrollo de Aplicaciones Web
Ingeniería en Sistemas Computacionales · UPIIZ · Instituto Politécnico Nacional

Aplicación web construida con **Spring Boot** y la plantilla **Sneat (Bootstrap 5)**,
con operaciones **CRUD vía AJAX + DataTables**, validaciones, envío de correos
(**JavaMail**) y generación de constancias en **PDF (OpenPDF)**.

---

## Funcionalidades

1. **Registro de aspirantes (público)** — `/registro`
   - Validación con HTML5 + expresiones regulares (teléfono de 10 dígitos).
   - Validación por **AJAX** de que el correo no se repita.
   - Alta por AJAX y **aviso por correo al administrador** del nuevo registro.
2. **Login del administrador** — `/login`
   - Validación de usuario/contraseña por **AJAX** y manejo de **sesión**.
   - Redirección con JavaScript a `/inicio` si las credenciales son correctas.
   - La opción **Salir** destruye las variables de sesión.
3. **CRUD de Carreras** — `/carreras` (DataTable + AJAX)
   - Alta, edición y baja mediante **modales**.
   - Botones de exportación Copy / CSV / Excel y buscador.
4. **Mantenimiento de Aspirantes** — `/aspirantes` (DataTable + AJAX)
   - Listado, **correo masivo**, **correo individual**, **ver datos** y
     **constancia en PDF**.
5. **Constancias** — `/constancias`
   - Generación de la constancia oficial (formato IPN) en PDF, embebida en un modal.

## Tecnologías

| Capa            | Tecnología                                            |
|-----------------|-------------------------------------------------------|
| Backend         | Spring Boot 3.3, Spring Web, Spring Data JPA          |
| Vistas          | Thymeleaf + plantilla Sneat (Bootstrap 5)             |
| Base de datos   | MySQL (Aiven)                                          |
| AJAX / tablas   | jQuery + DataTables (Buttons: Copy/CSV/Excel)         |
| Correo          | Spring Mail (JavaMail)                                 |
| PDF             | OpenPDF                                                |
| Build / Deploy  | Maven, Docker, Render                                  |

## Estructura del proyecto

```
src/main/java/com/upiiz/plantillas/
  ├── controllers/   AuthController, RegistroController, CarreraController,
  │                  AspiranteController, ViewController, GlobalExceptionHandler
  ├── entities/      Carrera, Aspirante, Usuario
  ├── models/        ApiResponse, LoginRequest, RegistroRequest, CorreoRequest
  ├── repositories/  *Repository (JPA)
  ├── services/      CarreraService, AspiranteService, UsuarioService,
  │                  EmailService, ConstanciaPdfService
  └── config/        WebConfig, AuthInterceptor, DataInitializer
src/main/resources/
  ├── static/dist/      plantilla Sneat (css, js, img, vendor) + JS propio
  ├── static/plugins/   DataTables
  └── templates/        auth/ (login, register, forgot-password), inicio,
                        carreras, aspirantes, constancias, fragments/
database/               proyectofinal.sql + DISENO_BD.md
```

## Configuración (variables de entorno)

Copia `.env.example` a `.env` y completa los valores (o configúralos en Render):

| Variable      | Descripción                                              |
|---------------|----------------------------------------------------------|
| `DB_URL`      | `jdbc:mysql://HOST:PUERTO/defaultdb?sslMode=REQUIRED`    |
| `DB_USER`     | Usuario de MySQL                                          |
| `DB_PASSWORD` | Contraseña de MySQL                                       |
| `MAIL_USER`   | Cuenta de correo emisora (Gmail)                          |
| `MAIL_PASS`   | Contraseña de aplicación de Gmail                         |
| `ADMIN_EMAIL` | Correo que recibe el aviso de nuevos registros           |
| `PORT`        | Puerto (Render lo asigna; en local por defecto 8080)     |

> El correo es opcional para que la app arranque: si no se configura, el sistema
> registra los datos y deja constancia en el log sin interrumpir el flujo.

## Ejecutar en local

```powershell
# Windows (PowerShell)
$env:DB_URL="jdbc:mysql://HOST:PUERTO/defaultdb?sslMode=REQUIRED"
$env:DB_USER="avnadmin"
$env:DB_PASSWORD="..."
.\mvnw.cmd spring-boot:run
```

Abre http://localhost:8080

**Credenciales del administrador (datos de ejemplo):** `admin` / `admin123`

## Base de datos

El esquema se crea automáticamente (`ddl-auto=update`). El diseño y el script
manual están en [`database/proyectofinal.sql`](database/proyectofinal.sql) y
[`database/DISENO_BD.md`](database/DISENO_BD.md).

## Despliegue en Render

1. Sube el repositorio a GitHub.
2. En Render: **New → Web Service → Build from a Dockerfile** (o usa `render.yaml`).
3. Configura las variables de entorno de la tabla anterior.
4. Render construye con el `Dockerfile` y publica la URL.

## Endpoints AJAX principales

| Método | Ruta                                  | Descripción                         |
|--------|---------------------------------------|-------------------------------------|
| POST   | `/api/auth/login`                     | Login del administrador             |
| POST   | `/api/auth/logout`                    | Cerrar sesión                       |
| GET    | `/api/registro/carreras`              | Carreras para el combo de registro  |
| GET    | `/api/registro/check-email?email=`    | Verifica que el correo no se repita |
| POST   | `/api/registro`                       | Alta de aspirante (público)         |
| GET/POST/PUT/DELETE | `/api/carreras[/{id}]`   | CRUD de carreras                    |
| GET    | `/api/aspirantes[/{id}]`              | Listado / detalle de aspirantes     |
| POST   | `/api/aspirantes/correo-masivo`       | Correo a todos los aspirantes       |
| POST   | `/api/aspirantes/{id}/correo`         | Correo individual                   |
| GET    | `/api/aspirantes/{id}/constancia`     | Constancia en PDF                   |

---

_Plantilla Sneat por ThemeSelection (versión free)._
