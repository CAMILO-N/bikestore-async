# BikeStore Async

Aplicación desarrollada como parte de la investigación de **Arquitectura Orientada a Servicios (SOA)** para la materia de Arquitectura y Diseño de Software — Ingeniería en Software, UIDE.

---

## De que trata

BikeStore es una tienda de bicicletas ficticia. Esta aplicación simula lo que ocurre **desde que un cliente confirma un pedido** hasta que recibe su correo de confirmación.

En lugar de que todo ocurra en un solo paso, el sistema usa **mensajería asíncrona con RabbitMQ**: cada parte del proceso es independiente y no necesita esperar a la siguiente para continuar. Esto es exactamente lo que propone una arquitectura orientada a servicios.

---

## Como funciona el flujo

```
Cliente hace un pedido
        ↓
  OrderProducer publica el mensaje en RabbitMQ
        ↓
  PaymentWorker intenta cobrar (50% de probabilidad de fallo)
     ↓ exito                        ↓ falla 3 veces
EmailWorker envia              Dead Letter Queue
confirmacion por email         (pedido guardado para revision)
```

### Los componentes

| Componente | Que hace |
|---|---|
| `OrderController` | Recibe el pedido del cliente via HTTP |
| `OrderProducer` | Convierte el pedido en un mensaje y lo manda al broker |
| `PaymentWorker` | Procesa el cobro. Tiene 3 intentos antes de rendirse |
| `EmailWorker` | Envia el correo de confirmacion si el pago fue exitoso |
| `DlqWatcher` | Registra los pedidos que fallaron los 3 intentos (Dead Letter Queue) |

---

## La parte importante: reintentos y Dead Letter Queue

El ejercicio pide demostrar tres escenarios:

1. **Pago exitoso** — el pedido se cobra y se envia el email sin problemas
2. **Reintento con exito** — el primer intento falla, pero el segundo o tercero funciona
3. **Dead Letter Queue** — los 3 intentos fallan y el pedido se manda a una cola especial para analisis

El 50% de probabilidad de fallo en el cobro es intencional para que los tres escenarios ocurran de forma natural al enviar varios pedidos.

---

## Monitor en tiempo real

La aplicacion incluye una interfaz web en `http://localhost:8080` que muestra:

- Un formulario para crear pedidos
- Un feed de eventos en vivo con cada paso del proceso
- Contadores acumulados de pedidos enviados, pagos exitosos, fallos y mensajes en DLQ

---

## Tecnologias usadas

- **Java 17** con Spring Boot
- **RabbitMQ** como broker de mensajeria
- **Maven** para la construccion del proyecto
- HTML y JavaScript puro para la interfaz web

---

## Como correrlo

1. Tener RabbitMQ corriendo localmente (puerto 5672)
2. Compilar con Maven:
```
mvn package -DskipTests
```
3. Ejecutar:
```
java -jar target/bikestore-async-1.0.0.jar
```
4. Abrir `http://localhost:8080`

---

## Autor

Camilo Nuñez — Ingenieria en Software, UIDE
