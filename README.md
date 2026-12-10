# Eventos · Semana 7 · Microservicios + RabbitMQ

Sistema de venta de entradas para eventos. Login y roles con **Microsoft Entra ID**, peticiones por **AWS API Gateway** y despliegue en **EC2** con GitHub Actions.

## Microservicios

| Microservicio | Qué hace | Base de datos | Puerto | Estado |
|---|---|---|---|---|
| [**ms-compras**](ms-compras/README.md) | Eventos, compras y resumen de compra (boleta) | MySQL (RDS en la EC2) | 8081 |  Casi Listo |
| [**ms-resumenes**](ms-resumenes/README.md) | Guarda los resúmenes que llegan por RabbitMQ | MySQL (RDS en la EC2) | 8082 | En desarrollo S7 |

## Flujo

```mermaid
flowchart LR
    U["Usuario<br/>(Postman)"]
    E["Microsoft Entra ID<br/>login + roles"]
    G["AWS API Gateway<br/>autorizador JWT"]

    subgraph EC2["AWS EC2 · Docker Compose"]
        C["ms-compras :8081<br/>PRODUCTOR"]
        Q["RabbitMQ<br/>cola de boletas"]
        R["ms-resumenes :8082<br/>CONSUMIDOR"]
    end

    DB1[("AWS RDS MySQL<br/>eventos + compras")]
    DB2[("AWS RDS MySQL<br/>RESUMEN_COMPRA")]

    U -- "1 · login" --> E
    E -- "2 · token con roles" --> U
    U -- "3 · petición + token" --> G
    G --> C
    G --> R
    C --> DB1
    C -. "4 · boleta (sprint)" .-> Q
    Q -. "5 · la consume (sprint)" .-> R
    R --> DB2
```

Las líneas punteadas se construyen en el sprint.

## Roles

Se asignan en Entra ID (*Aplicaciones empresariales → Usuarios y grupos*) y llegan en el claim `roles` del token.

| Rol | Qué puede hacer |
|---|---|
| **ADMIN** | Crear eventos, ver todas las compras (también las desactivadas) y desactivar compras |
| **CLIENTE** | Reservar entradas y ver o filtrar **sus** compras |

## Correr en tu computador

```bash
cp .env.example .env          # completa las variables ENTRA_* (las mismas de la semana 5)
docker compose up --build     # MySQL + ms-compras en http://localhost:8081
```



## Despliegue (GitHub Actions)

### Secrets 

| Para qué | Secrets |
|---|---|
| Docker Hub | `DOCKERHUB_USERNAME` · `DOCKERHUB_TOKEN` |
| EC2 | `EC2_HOST` · `EC2_USER` · `EC2_SSH_KEY` |
| RDS (BD de compras) | `DB_HOST` · `DB_USER` · `DB_PASSWORD` |

### Variables (pestaña *Variables*)

| Para qué | Variable |
|---|---|
| Nombre de la BD | `DB_NAME` (por defecto `compras_db`) |
| Entra ID | `ENTRA_ISSUER` · `ENTRA_JWKS_URI` · `ENTRA_AUDIENCE` |

