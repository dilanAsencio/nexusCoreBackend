# NexusCore Backend

Este repositorio contiene el backend para la plataforma NexusCore Académico, un sistema integral de gestión escolar.

## Tecnologías

* **Spring Boot**: Framework para el desarrollo de aplicaciones Java
* **Spring Security**: Manejo de autenticación y autorización
* **Spring Data JPA**: Acceso a datos con JPA
* **PostgreSQL**: Base de datos principal
* **Redis**: Caché y almacenamiento de sesiones
* **JWT**: Autenticación basada en tokens
* **Docker**: Contenerización para desarrollo y despliegue
* **Flyway**: Migraciones de base de datos

## Requisitos

* Java 17 o superior
* Maven 3.6 o superior
* Docker y Docker Compose (para desarrollo local)
* Git

## Flujo de trabajo con forks

Este proyecto utiliza un flujo de trabajo basado en forks. Cada desarrollador debe:

1. **Hacer fork** del repositorio oficial al inicio del proyecto
2. **Trabajar en su propio fork** para desarrollo
3. **Enviar PR (Pull Request)** al repositorio oficial cuando una característica esté lista

### Configuración inicial

```bash
# 1. Hacer fork del repositorio a través de la interfaz de GitLab

# 2. Clonar tu fork
git clone https://gitlab.com/TU_USUARIO/nexuscore-backend.git
cd nexuscore-backend

# 3. Añadir el repositorio original como remote "upstream"
git remote add upstream https://gitlab.com/USUARIO_OFICIAL/nexuscore-backend.git

# 4. Verificar los remotes configurados
git remote -v
# Debería mostrar:
# origin    https://gitlab.com/TU_USUARIO/nexuscore-backend.git (fetch)
# origin    https://gitlab.com/TU_USUARIO/nexuscore-backend.git (push)
# upstream  https://gitlab.com/USUARIO_OFICIAL/nexuscore-backend.git (fetch)
# upstream  https://gitlab.com/USUARIO_OFICIAL/nexuscore-backend.git (push)
```

### Manteniendo tu fork actualizado

```bash
# Actualizar tu rama principal antes de comenzar una nueva característica
git checkout develop
git fetch upstream
git merge upstream/develop
git push origin develop
```

### Desarrollo de nuevas características

```bash
# 1. Partir siempre desde develop actualizado
git checkout develop
git pull upstream develop

# 2. Crear rama para la nueva característica
git checkout -b feature/nombre-caracteristica

# 3. Realizar cambios y hacer commit
git add .
git commit -m "feat(modulo): implementar característica X"

# 4. Subir cambios a tu fork
git push origin feature/nombre-caracteristica
```

### Política de un solo commit por Pull Request

Cada PR debe contener **un solo commit**. Si necesitas hacer cambios adicionales después de enviar un PR:

```bash
# 1. Hacer cambios en los archivos

# 2. Agregar los cambios al commit existente
git add .
git commit --amend --no-edit  # Mantiene el mensaje de commit original

# 3. Forzar actualización en tu fork
git push -f origin feature/nombre-caracteristica
```

### Creación de Pull Requests

1. Navega a tu fork en GitLab
2. Selecciona la rama que deseas enviar
3. Haz clic en "New pull request" o "Merge request"
4. Selecciona el repositorio original (upstream) como destino
5. Asegúrate de que la PR tiene:
   - Un título claro y descriptivo siguiendo Conventional Commits
   - Una descripción detallada de los cambios
   - Referencias a issues relacionados (#123)
   - Solo UN commit (importante)

## Instalación para desarrollo

```bash
# Instalar dependencias y compilar
./mvnw clean install

# Crear archivo application-dev.yml basado en el ejemplo (si es necesario)
cp src/main/resources/application.yml src/main/resources/application-dev.yml

# Editar las variables de entorno según sea necesario
```

## Desarrollo

### Usando Maven

```bash
# Iniciar servidor de desarrollo
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

La aplicación estará disponible en `http://localhost:8080/api`.

### Usando Docker Compose

```bash
# Construir e iniciar los contenedores
docker-compose -f docker/docker-compose.yml up -d

# Ver logs
docker-compose -f docker/docker-compose.yml logs -f app
```

## Construcción para producción

```bash
# Construir la aplicación
./mvnw clean package -P prod

# Construir imagen Docker
docker build -t nexuscore/backend:latest -f docker/Dockerfile .
```

## Estructura de ramas en el repositorio oficial

* `release/stable`: Rama principal para código de producción
* `develop`: Rama de integración para desarrollo
* `feature/*`: Ramas para nuevas características (solo en forks personales)
* `bugfix/*`: Ramas para corrección de errores (solo en forks personales)
* `hotfix/*`: Ramas para correcciones urgentes en producción

## Convenciones de código

### Commits

Seguimos el formato de [Conventional Commits](https://www.conventionalcommits.org/):

```
<tipo>[ámbito opcional]: <descripción>

[cuerpo opcional]

[footer(s) opcional]
```

Tipos comunes:
* `feat`: Nueva característica
* `fix`: Corrección de errores
* `docs`: Cambios en documentación
* `chore`: Tareas rutinarias, mantenimiento
* `refactor`: Cambios que no corrigen errores ni añaden características
* `test`: Añadir o modificar pruebas

Ejemplo:
```
feat(auth): implementar autenticación con JWT

- Añadir generación de tokens JWT
- Configurar validación de tokens
- Implementar endpoints de login y refresh

Issue: #123
```

## Estructura del Proyecto

```
nexuscore-backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── nexuscore/
│   │   │           ├── auth/                  # Módulo de autenticación
│   │   │           │   ├── config/            # Configuraciones de seguridad
│   │   │           │   ├── controller/        # Controladores REST
│   │   │           │   ├── dto/               # Objetos de transferencia de datos
│   │   │           │   ├── exception/         # Excepciones personalizadas
│   │   │           │   ├── model/             # Entidades JPA
│   │   │           │   ├── repository/        # Repositorios JPA
│   │   │           │   └── service/           # Servicios de negocio
│   │   │           ├── common/                # Componentes compartidos
│   │   │           │   ├── config/            # Configuraciones comunes
│   │   │           │   ├── exception/         # Manejo global de excepciones
│   │   │           │   ├── security/          # Componentes de seguridad
│   │   │           │   └── util/              # Utilidades
│   │   │           └── NexusCoreApplication.java  # Clase principal
│   │   └── resources/
│   │       ├── application.yml                # Configuración principal
│   │       ├── application-dev.yml            # Configuración para desarrollo
│   │       ├── application-prod.yml           # Configuración para producción
│   │       └── db/
│   │           └── migration/                 # Migraciones Flyway
│   └── test/
│       └── java/
│           └── com/
│               └── nexuscore/
│                   ├── auth/                  # Tests para el módulo de autenticación
│                   └── common/                # Tests para componentes comunes
├── docker/
│   ├── Dockerfile                             # Dockerfile para la aplicación
│   └── docker-compose.yml                     # Configuración para desarrollo local
├── .gitignore
├── mvnw                                       # Maven Wrapper
├── mvnw.cmd                                   # Maven Wrapper para Windows
├── pom.xml                                    # Configuración de Maven
└── README.md                                  # Documentación
```

### Estructura por Módulo

Cada módulo funcional sigue esta estructura de paquetes:

```
módulo/
├── config/            # Configuraciones específicas del módulo
├── controller/        # Controladores REST
├── dto/               # Objetos de transferencia de datos
├── exception/         # Excepciones específicas del módulo
├── model/             # Entidades JPA
├── repository/        # Repositorios JPA
└── service/           # Servicios de negocio
```

### Estilo de código

* Sigue las convenciones de Java y Spring Boot
* Usa Lombok para reducir código boilerplate
* Organiza las clases en paquetes por funcionalidad
* Mantén las clases pequeñas y con una única responsabilidad
* Escribe pruebas unitarias y de integración

## Módulos principales

* **Control de Autenticación**: Gestión de usuarios, autenticación y autorización
* **Control de Acceso**: Gestión de accesos físicos y virtuales
* **Control de Activos**: Gestión de activos fijos y temporales
* **Control de Agendas**: Gestión de calendarios y programación

## Documentación de API

La documentación de la API está disponible usando Swagger UI cuando la aplicación está en ejecución:

```
http://localhost:8080/api/swagger-ui.html
```

## Licencia

Propiedad de Secure Core Consulting SAS. Todos los derechos reservados.