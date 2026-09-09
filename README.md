# SegundUM

Backend de una plataforma de compraventa de segunda mano entre usuarios. Implementado en Java con JAX-RS (Jersey) siguiendo arquitectura hexagonal (puertos y adaptadores), con integración asíncrona vía RabbitMQ.

## Tecnologías

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Jersey](https://img.shields.io/badge/JAX--RS-Jersey_2.41-brightgreen)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36?logo=apachemaven)
![EclipseLink](https://img.shields.io/badge/ORM-EclipseLink_2.7-lightgrey)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-5.x-FF6600?logo=rabbitmq)

## Características

- **Gestión de usuarios**: alta, modificación, búsqueda y autenticación por credenciales
- **Autenticación JWT** (HS256) con soporte de cookie `jwt` y cabecera `Authorization: Bearer`
- **Login con GitHub** mediante identificador OAuth2 (`idGithub`)
- **Contadores de actividad** por usuario (compras y ventas), actualizados vía eventos
- **Mensajería asíncrona** con RabbitMQ: publica `bus.usuarios.creado` y consume `bus.compraventas.creada`
- **Arquitectura hexagonal**: puertos de entrada/salida claramente separados de la implementación

## Arquitectura

```mermaid
graph TB
    REST[adaptadores/entrada<br/>REST JAX-RS + filtro JWT] --> Puertos[puertos<br/>interfaces entrada/salida]
    RabbitIn[adaptadores/entrada/rabbitmq<br/>Consumidor] --> Puertos
    Puertos --> Servicios[servicios<br/>lógica de negocio]
    Servicios --> Repo[repositorios<br/>JPA]
    Repo --> DB[(MySQL)]
    Servicios --> RabbitOut[adaptadores/salida/rabbitmq<br/>Publicador]
```

Arquitectura hexagonal: la lógica de negocio en `servicios/` solo conoce los `puertos/`
(interfaces), nunca los adaptadores concretos. Eso permite que tanto el REST (JAX-RS) como el
consumidor de RabbitMQ entren por el mismo puerto de entrada, y que la persistencia (JPA/MySQL) o
la publicación de eventos (RabbitMQ) se puedan sustituir sin tocar la lógica de negocio.

## Estructura del proyecto

```
src/main/java/
├── repositorio/               # Factoría JPA genérica + excepciones
├── utils/                     # EntityManagerHelper, PropertiesReader
└── usuarios/
    ├── adaptadores/
    │   ├── entrada/rabbitmq/  # Consumidor RabbitMQ + ContextListener
    │   └── salida/rabbitmq/   # Publicador de eventos
    ├── modelo/                # Entidad Usuario (JPA)
    ├── puertos/               # Interfaces de entrada y salida
    ├── repositorios/          # IRepositorioUsuarios + implementación JPA
    ├── rest/                  # Controlador REST (JAX-RS) + filtro JWT + DTOs
    └── servicios/             # Lógica de negocio + FactoriaServicios
```

## API REST

Base path: `/api/usuarios`

| Método | Ruta | Descripción | Auth |
|--------|------|-------------|------|
| `POST` | `/api/usuarios` | Registro de nuevo usuario | — |
| `POST` | `/api/usuarios/verificar-credenciales` | Login por email y clave | — |
| `GET` | `/api/usuarios/verificar-github/{login}` | Login por GitHub login | — |
| `GET` | `/api/usuarios/{id}` | Obtener datos de usuario | JWT |
| `PATCH` | `/api/usuarios/{id}` | Modificar usuario | JWT (propio) |
| `GET` | `/api/usuarios` | Listar todos los usuarios | JWT |
| `GET` | `/api/usuarios/{id}/nombre` | Obtener nombre y apellidos | — |

## Requisitos

- Java 21+
- Maven 3.6+
- MySQL 8.0
- RabbitMQ 3.x

## Ejecución

```bash
cd segundum-main/segundummontalbanatencia

# Compilar y empaquetar como WAR
mvn clean package -DskipTests

# Desplegar el WAR en Tomcat 9
# El WAR generado estará en target/*.war
```

Configurar las variables de entorno antes de arrancar Tomcat:

```bash
MYSQL_HOST=localhost
MYSQL_PORT=3306
MYSQL_DATABASE=usuarios_db
MYSQL_USER=root
MYSQL_PASSWORD=<password>
RABBITMQ_HOST=localhost
```

## Tests

```bash
mvn test  # Requiere Docker (Testcontainers: RabbitMQ + H2)
```

## Autores

Proyecto académico — **Universidad de Murcia**.

- José Luis García Valverde

## Licencia

MIT — ver [`LICENSE`](./LICENSE).
