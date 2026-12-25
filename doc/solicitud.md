Prueba técnica: Líder Técnico Java
Dec 16, 2026 · Martin
Gracias por continuar en nuestro proceso. Esta prueba consiste en construir dos 
microservicios en Java con Spring Boot que se comunican entre sí, y entregarlos en un 
repositorio Git que nuestro equipo pueda instalar siguiendo tu README.
Plazo y condiciones
• Plazo: 48 horas desde que recibes este documento. Fecha y hora límite: [completar 
antes de enviar].
• Esfuerzo esperado: entre 8 y 10 horas de trabajo. No es necesario hacer todos los 
puntos adicionales.
• Herramientas: puedes usar las que uses en tu día a día, incluida la inteligencia 
artificial. En la siguiente entrevista explicarás tu solución y harás un cambio en vivo 
sobre tu código, así que debes entender todo lo que entregues.
• Dudas: si algo no está claro, toma un supuesto razonable y anótalo en el README. 
También puedes escribir a [correo de contacto].
Contexto y qué debes construir
El banco necesita digitalizar su catálogo de productos financieros: cuentas de ahorros, 
cuentas corrientes, CDT, tarjetas de crédito y créditos de consumo. Las áreas comerciales 
registran los productos, los clientes solicitan abrirlos desde la app y un asesor aprueba 
cada solicitud.
Debes construir dos microservicios en Java 17 o superior con Spring Boot 3, cada uno con 
su propia base de datos.
Microservicio de productos
Es el dueño del catálogo. Debe permitir:
1. Registrar un producto con: código único, nombre, tipo (de la lista anterior), 
descripción, tasa de interés anual (%), monto mínimo de apertura, moneda (COP o 
USD), estado (activo o inactivo) y fechas de creación y actualización.
2. Consultar un producto por su código.
3. Listar productos con paginación y filtros por tipo, estado y rango de tasa.
4. Actualizar un producto.
1 / 5


5. Desactivar un producto. No se borra: queda inactivo y deja de aparecer para la app de 
clientes.
Microservicio de solicitudes
Recibe las solicitudes de apertura de los clientes. Debe permitir:
1. Crear una solicitud con: número de documento del cliente, código del producto, 
monto inicial y moneda. Si pasa las validaciones queda “pendiente”; si no, queda 
“rechazada” con el motivo.
2. Aprobar una solicitud pendiente (la acción del asesor).
3. Consultar una solicitud por su identificador y listar las solicitudes de un cliente.
Comunicación entre microservicios
Esta es la parte central de la prueba. Los microservicios deben comunicarse de dos 
formas:
1. Comunicación directa (REST), obligatoria. Al crear una solicitud, el microservicio de 
solicitudes consulta al de productos para validar que el producto exista, que esté 
activo, que la moneda coincida y que el monto inicial cubra el monto mínimo.
2. Comunicación por eventos (Kafka o RabbitMQ), obligatoria. Cuando se desactiva un 
producto, el microservicio de productos publica un evento. El de solicitudes lo recibe 
y pasa a “rechazada” toda solicitud pendiente de ese producto, con el motivo 
“producto desactivado”.
Si el microservicio de productos no responde, una solicitud no puede aprobarse por error 
ni perderse en silencio: el cliente debe recibir una respuesta clara para intentar más tarde.
Reglas de negocio
• El código del producto es único y no se puede modificar.
• La tasa debe estar entre 0 % y 100 %, y el monto mínimo no puede ser negativo.
• Los productos en USD solo pueden ser cuentas de ahorros o CDT.
• Un producto inactivo no se puede actualizar hasta que se reactive.
• Un cliente no puede tener dos solicitudes pendientes del mismo producto.
• La consulta de un producto por código se usa mucho y debe responder rápido.
2 / 5


Requisitos técnicos obligatorios
• Java 17 o superior y Spring Boot 3 (Spring MVC, Spring Data JPA y validaciones) en 
ambos microservicios.
• Una base de datos por microservicio (pueden ser dos esquemas del mismo 
PostgreSQL, MySQL u Oracle), con scripts versionados en Flyway o Liquibase.
• Comunicación REST entre microservicios (RestClient, WebClient u OpenFeign) y por 
eventos con Kafka o RabbitMQ.
• Pruebas automáticas con JUnit 5 y Mockito en ambos microservicios, incluida una que 
simule la respuesta del otro microservicio.
• Maven o Gradle.
• Docker: docker compose up debe levantar los dos microservicios, sus bases de datos 
y el broker de mensajería.
• Manejo de errores con mensajes claros y los códigos HTTP correctos.
Puntos adicionales (opcionales)
No son obligatorios, pero nos ayudan a conocer mejor tu nivel:
• Arquitectura hexagonal o limpia, y patrones de diseño donde aporten valor.
• Caché en el microservicio de productos (Spring Cache con Caffeine o Redis), que se 
actualice cuando el producto cambia.
• Resiliencia en la llamada entre microservicios: tiempo máximo de espera, reintentos y 
circuit breaker (Resilience4j).
• Consumidor de eventos que no falle si recibe el mismo evento dos veces.
• API Gateway (Spring Cloud Gateway) como entrada única a los dos microservicios.
• Seguridad con Spring Security y JWT: solo un rol administrador gestiona productos y 
solo un asesor aprueba solicitudes.
• Un identificador de correlación que viaje entre los dos microservicios y aparezca en 
los logs.
• Documentación de la API con OpenAPI/Swagger.
• Pruebas de integración con Testcontainers y reporte de cobertura (JaCoCo).
• Pipeline de integración continua (GitHub Actions, GitLab CI o similar).
• Frontend en Angular con el catálogo y el formulario de solicitud.
3 / 5


Entrega
1. Repositorio Git
Sube tu solución a un repositorio en GitHub, GitLab o Bitbucket y envía el enlace a [correo 
de contacto] antes de la hora límite.
• Puede ser un solo repositorio con una carpeta por microservicio (y otra para el 
frontend, si lo haces) o un repositorio por microservicio.
• Si el repositorio es privado, da acceso de lectura a [correo o usuario que indique el 
banco].
• Ve subiendo tu avance con commits frecuentes y mensajes claros. No subas todo en 
un único commit.
• No subas contraseñas ni llaves reales. Usa variables de entorno e incluye un archivo 
de ejemplo ( .env.example ).
• No subas carpetas generadas como target , build o node_modules ; usa un 
.gitignore .
2. Instalación desde el repositorio
Nuestro equipo clonará tu repositorio en un equipo limpio, que solo tiene Git y Docker, y lo 
instalará siguiendo únicamente tu README. Si no se puede levantar con esas 
instrucciones, la prueba no se podrá evaluar. Antes de entregar, te recomendamos 
clonarlo en otra carpeta y probar la instalación desde cero.
3. README
El archivo README.md, en la raíz del repositorio, debe incluir:
1. Descripción de la solución y las principales decisiones técnicas, con su porqué (por 
ejemplo, por qué elegiste Kafka o RabbitMQ).
2. Requisitos previos para instalarla (versiones de Docker, Java u otros, si aplican).
3. Pasos de instalación, comando por comando: clonar, configurar variables de entorno y 
levantar con docker compose up .
4. Direcciones y puertos de cada microservicio (y de Swagger o del frontend, si los 
hiciste), y usuarios de prueba si agregaste seguridad.
5. Cómo correr las pruebas automáticas.
6. Ejemplos de uso de la API: peticiones de ejemplo o una colección de Postman incluida 
en el repositorio.
7. Cuáles puntos adicionales implementaste.
8. Qué supuestos tomaste y qué mejorarías con más tiempo.
4 / 5


4. Diagramas
Incluye tres diagramas en el repositorio, como imagen, PDF o Mermaid dentro del 
README:
• Arquitectura: los dos microservicios, sus bases de datos, el broker de mensajería y 
cómo se comunican.
• Modelo de datos: las tablas de cada microservicio y sus relaciones.
• Secuencia: el flujo de creación de una solicitud, que pasa por los dos microservicios.
Lista de verificación antes de enviar
El repositorio está en GitHub, GitLab o Bitbucket, y el banco tiene acceso.
Cloné el repositorio desde cero y docker compose up levanta todo siguiendo el 
README.
Las pruebas automáticas pasan.
El README tiene los ocho puntos de la sección 3.
Los tres diagramas están en el repositorio.
No hay contraseñas ni llaves reales en el código.
Qué sigue
Revisaremos tu entrega en los días siguientes. Si avanzas, te invitaremos a una entrevista 
de unos 90 minutos: en la primera parte presentarás tu solución con tus diagramas, 
responderás preguntas sobre tus decisiones y harás un cambio pequeño en vivo; en la 
segunda conversaremos sobre tu experiencia liderando equipos.
Te daremos respuesta sobre el resultado en máximo 5 días hábiles después de la entrega. 
¡Éxitos!
5 / 5
