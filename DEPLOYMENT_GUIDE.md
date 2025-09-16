# NexusCore Backend - Guía de Despliegue

## Resumen Rápido

### Configuración por Rama
- **Rama `develop`**: Base de datos remota + Backend expuesto vía Tailscale (para el equipo)
- **Rama `release/stable`**: Base de datos local (laptop siempre arriba)

### Comandos Principales
```bash
# Laptop (release/stable) - una vez a la semana
git pull origin release/stable
docker compose --env-file env.local up --build -d

# Máquina de desarrollo (develop) - para el equipo
git pull origin develop
docker compose --env-file env.remote up --build -d
```

## Configuración Plug-and-Play por Rama

Este proyecto está configurado para trabajar con diferentes entornos según la rama de Git:

- **Rama `develop`**: Conecta a base de datos remota y expone el backend a través de Tailscale
- **Rama `release/stable`**: Conecta a base de datos local para desarrollo local

## Perfiles Spring

### 🚀 Perfil `remote` (Rama develop)
- **Base de datos**: Remota (100.125.137.18:5432) vía Tailscale
- **Backend**: Expuesto a través de Tailscale para el equipo
- **Uso**: Para desarrollo colaborativo con base de datos compartida

### 🏠 Perfil `local` (Rama release/stable)
- **Base de datos**: Local (localhost:5432)
- **Backend**: Solo acceso local
- **Uso**: Para desarrollo local independiente

## Despliegue con Docker

### Rama `develop` (Base de datos remota - para el equipo)
```bash
# Trabajar en develop normalmente
git checkout develop
git pull origin develop

# Levantar con perfil remote
docker compose --env-file env.remote up --build -d
```

### Rama `release/stable` (Base de datos local - laptop siempre arriba)
```bash
# Actualizar código (una vez a la semana o cuando necesites)
git pull origin release/stable

# Levantar con perfil local
docker compose --env-file env.local up --build -d
```

## Configuración de Tailscale

### 1. Instalar Tailscale
```bash
# Windows
winget install Tailscale.Tailscale

# O descargar desde: https://tailscale.com/download
```

### 2. Iniciar sesión
```bash
tailscale up
```

### 3. Obtener IP de Tailscale
```bash
tailscale ip
```

### 4. Configurar Firewall de Windows
1. Panel de control → Firewall → Reglas de entrada
2. Nueva regla → Puerto TCP 8080 → Permitir
3. Perfil privado → Nombrarla "NexusCore 8080"

## URLs de Acceso

### Rama `develop` (Backend expuesto)
- **Backend API**: `http://[TAILSCALE_IP]:8080`
- **Swagger UI**: `http://[TAILSCALE_IP]:8080/swagger-ui.html`
- **Health Check**: `http://[TAILSCALE_IP]:8080/actuator/health`

### Rama `release/stable` (Solo local)
- **Backend API**: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **Health Check**: `http://localhost:8080/actuator/health`

## Configuración del Frontend

### Para conectar al backend remoto (rama develop)
```javascript
// En el frontend, configurar la URL del backend
const API_BASE_URL = 'http://[TAILSCALE_IP]:8080/api';
```

### Para conectar al backend local (rama release/stable)
```javascript
// En el frontend, configurar la URL del backend local
const API_BASE_URL = 'http://localhost:8080/api';
```

## Variables de Entorno

### Archivo `env.remote` (para develop)
```bash
SPRING_PROFILES_ACTIVE=remote
DB_HOST=100.125.137.18      # Remote database via Tailscale
DB_PORT=5432
DB_NAME=nexuscore
DB_USERNAME=nexuscore_user
DB_PASSWORD=nexuscore_password
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:3001
```

### Archivo `env.local` (para release/stable)
```bash
SPRING_PROFILES_ACTIVE=local
DB_HOST_LOCAL=localhost
DB_PORT_LOCAL=5432
DB_NAME_LOCAL=nexuscore
DB_USERNAME_LOCAL=postgres
DB_PASSWORD_LOCAL=postgres
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:3001,http://localhost:8080
```

## Flujo de Trabajo Recomendado

### Para desarrollo colaborativo (máquina de desarrollo):
1. Trabajar en rama `develop`: `git pull origin develop`
2. Levantar con base de datos remota: `docker compose --env-file env.remote up --build -d`
3. El frontend se conecta a la IP de Tailscale

### Para desarrollo local (laptop siempre arriba):
1. Actualizar código: `git pull origin release/stable` (una vez a la semana)
2. Levantar con base de datos local: `docker compose --env-file env.local up --build -d`
3. El frontend se conecta a localhost

## Comandos Útiles

### Ver logs
```bash
# Ver logs de la aplicación
docker compose logs -f app

# Ver logs de todos los servicios
docker compose logs -f
```

### Detener servicios
```bash
# Detener todos los servicios
docker compose down

# Detener y eliminar volúmenes
docker compose down -v
```

### Reconstruir
```bash
# Reconstruir sin cache
docker compose build --no-cache

# Reconstruir y levantar
docker compose up --build -d
```

### Comandos rápidos
```bash
# Actualizar y levantar (laptop)
git pull origin release/stable && docker compose --env-file env.local up --build -d

# Actualizar y levantar (desarrollo)
git pull origin develop && docker compose --env-file env.remote up --build -d
```

## Troubleshooting

### Problemas con Tailscale:
```bash
# Verificar estado
tailscale status

# Reiniciar servicio
tailscale down && tailscale up

# Verificar conectividad
ping [TAILSCALE_IP]
```

### Problemas con base de datos:
```bash
# Verificar conexión remota
telnet 100.125.137.18 5432

# Verificar conexión local
telnet localhost 5432
```

### Problemas con puertos:
```bash
# Verificar puerto 8080
netstat -an | findstr :8080

# Verificar puerto 5432
netstat -an | findstr :5432
```

## Archivos de Configuración

- `application.yml` - Configuración por defecto
- `application-remote.yml` - Configuración para perfil remote
- `application-local.yml` - Configuración para perfil local
- `application-prod.yml` - Configuración para producción
- `docker-compose.yml` - Configuración de Docker
- `env.remote` - Variables para perfil remote
- `env.local` - Variables para perfil local

## Notas Importantes

1. **Seguridad**: Los archivos `env.*` contienen secretos. No los commitees al repositorio.
2. **Puertos**: El puerto 8080 debe estar disponible y permitido en el firewall.
3. **Base de datos**: Asegúrate de que PostgreSQL esté corriendo localmente para el perfil local.
4. **Tailscale**: Solo los usuarios autorizados tendrán acceso al backend remoto.
5. **CORS**: Configura `CORS_ALLOWED_ORIGINS` según los orígenes que necesites.

## Desarrollo sin Docker

Si prefieres ejecutar sin Docker:

### Rama `develop` (máquina de desarrollo)
```bash
git pull origin develop
export SPRING_PROFILES_ACTIVE=remote
./mvnw spring-boot:run
```

### Rama `release/stable` (laptop)
```bash
git pull origin release/stable
export SPRING_PROFILES_ACTIVE=local
./mvnw spring-boot:run
```
