# Closet Circular

Tienda de ropa de segunda mano. Mucha ropa en buen estado se queda guardada o se tira, y quien la vende por redes termina apartando la misma prenda a varias personas. Aquí cada prenda es una pieza única: una sola persona la puede apartar, la recoge en un punto de entrega y paga al recibirla.

- **Front:** React + Vite.
- **API:** Spring Boot 4 (Java 25) y Spring Security con JWT.
- **Datos:** MySQL 8.
- **Despliegue:** Docker Compose en una EC2 con Jenkins (pipelines de test y prod), detrás de un proxy inverso nginx con HTTPS.

## Roles

| Rol | Qué puede hacer |
| --- | --- |
| SuperAdmin | Alta, cambios y bajas de categorías, puntos de entrega y usuarios. Puede quitar prendas |
| Vendedor | Publica, edita y elimina sus prendas con foto. Marca entregas o cancela apartados |
| Cliente | Busca por texto, categoría y talla. Aparta prendas y puede cancelar |

El catálogo se ve sin cuenta. En el registro solo se puede elegir comprar o vender. El primer SuperAdmin se crea al arrancar con `ENV_ADMIN_CORREO` y `ENV_ADMIN_PASS`.

Seguridad: contraseñas con BCrypt, tokens de 8 horas, validación de datos en la API, permisos por rol en cada endpoint y espera de 5 minutos después de 5 contraseñas incorrectas. Cada vendedor solo toca sus prendas y cada cliente sus apartados.

## Flujo de un apartado

```
DISPONIBLE ──apartar──► APARTADA ──entregar──► VENDIDA
     ▲                     │
     └──────cancelar───────┘
```

Apartar es un solo `UPDATE ... WHERE disponibilidad = 'DISPONIBLE'`: si dos personas dan clic a la vez, MySQL deja pasar a una y la otra recibe un aviso.

## Flujo de ramas y despliegue

```
main (subida inicial, no se toca)    develop ──PR──► test ──PR──► prod
```

| Rama | Ambiente | Pipeline | Credencial en Jenkins | Base |
| --- | --- | --- | --- | --- |
| `develop` | tu computadora | no lleva | no lleva | `docker-compose.dev.yml` |
| `test` | `/closet-test/` | `closet-circular-test` | `closet-env-test` | `closet_circular_test`, con datos de ejemplo |
| `prod` | `/closet/` | `closet-circular-prod` | `closet-env-prod` | `closet_circular`, sin datos de ejemplo |

Los dos pipelines usan el mismo `Jenkinsfile`: la rama decide el ambiente. Hay un solo webhook por repositorio.

El proxy inverso, certbot y MySQL son compartidos por los proyectos de la EC2 y están en la carpeta `infra/` del repositorio [ruta-viva](https://github.com/angelOcampoM/ruta-viva). Deben estar arriba antes del primer despliegue, porque ahí se crea la red `closet-net`. Los contenedores de este repositorio solo hablan HTTP.

## Desarrollo local

```
docker compose -f docker-compose.dev.yml up -d
cd servicio && mvn spring-boot:run      # API en :8080
cd cliente && npm install && npm run dev
```

El SuperAdmin local es `admin@closet.local` con la contraseña `admin-local`. También hay `vendedora@ejemplo.mx` y `cliente@ejemplo.mx` con la misma contraseña.
