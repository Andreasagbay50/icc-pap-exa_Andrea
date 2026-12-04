# icc-pap-exa

**Programación Aplicada · Universidad Politécnica Salesiana · 10 puntos**

## Contexto

El laboratorio recibe solicitudes de acceso desde formularios institucionales. Necesita una configuración común, pasos que puedan combinarse para procesar las solicitudes y un mecanismo para avisar a quienes deben actuar cuando se acepta un registro. La auditoría debe conservar también los intentos rechazados.

Completa los cinco archivos con `TODO`. A partir de los requerimientos, identifica qué decisión de diseño corresponde a cada responsabilidad.

## Contratos de implementación

| Clase | Firmas públicas y comportamiento esperado |
|---|---|
| `ConfiguracionRegistro` | `static ConfiguracionRegistro obtenerInstancia()` devuelve la misma instancia no nula en llamadas sucesivas. La clase tiene constructor privado. `Set<String> dominiosPermitidos()` devuelve el conjunto inmodificable con `ups.edu.ec` y `est.ups.edu.ec`, en minúsculas. |
| `RegistroBase` | Constructor público sin argumentos. `boolean registrar(Solicitud solicitud)` acepta si la solicitud y su código existen y el código no está vacío ni compuesto solo por espacios en blanco según `String.isBlank()`. El correo se verifica en otra etapa. |
| `RegistroCorreo` | Constructor `RegistroCorreo(Registro siguiente)`. `boolean registrar(Solicitud solicitud)` rechaza un correo inválido o una solicitud nula sin invocar al registro recibido. Si el correo es válido, entrega la misma solicitud una sola vez al registro recibido y devuelve su resultado. Consulta los dominios en `ConfiguracionRegistro`. |
| `RegistroAuditoria` | Constructor `RegistroAuditoria(Registro siguiente)`. `boolean registrar(Solicitud solicitud)` entrega la solicitud una sola vez al registro recibido, registra el resultado con el código original y devuelve ese resultado. Para una solicitud nula, el código en el historial es `null`. `List<Intento> historial()` devuelve una instantánea inmodificable en orden de procesamiento. Cada instancia conserva su propio historial. |
| `ServicioRegistro` | Constructor `ServicioRegistro(Registro registro)`. `void suscribir(OyenteRegistro oyente)` y `void desuscribir(OyenteRegistro oyente)` administran los destinatarios. `boolean registrar(Solicitud solicitud)` solicita el registro una sola vez y comunica la misma solicitud a los suscritos solo cuando se acepta. Devuelve el resultado del registro. |

`Registro`, `OyenteRegistro`, `Solicitud` e `Intento` ya están definidos. Los registros que se reciben por constructor y los oyentes que se pasan a los métodos son no nulos. Cada oyente se notifica una vez por aceptación y en orden de suscripción. Suscribir de nuevo un oyente activo conserva su posición. Quitar un oyente ausente no afecta a los demás. No se exige procesar llamadas concurrentes ni manejar excepciones de los colaboradores.

### Regla del correo institucional

- Usa una expresión regular de Java para validar la dirección completa. La parte local empieza y termina con una letra ASCII o un dígito. Puede tener un carácter. En el interior también se aceptan punto, guion y guion bajo, incluso consecutivos.
- Admite solo los dominios autorizados, sin distinguir mayúsculas y minúsculas. Sus puntos son literales. Rechaza espacios, saltos de línea, direcciones incompletas y entradas nulas o vacías. Conserva el texto original.

### Proceso completo

La aplicación entregada ya lee `src/main/resources/solicitudes.csv` y conecta las etapas en el orden requerido. La auditoría incluye todos los intentos del archivo, mientras que los oyentes reciben únicamente las solicitudes aceptadas. El CSV conserva 12 registros fijos y se reutiliza en las pruebas. `aceptada` es un resultado de referencia para comparar con el resultado calculado.

El [diagrama UML](docs/uml.md) especifica el paquete, las clases y las firmas. Mantén los nombres, la visibilidad y los tipos de retorno. Un nombre o firma incorrectos impiden comprobar el criterio que depende de ellos. Si el cambio rompe la compilación, JUnit no puede producir una nota válida. Modifica solo los cinco archivos con `TODO` y conserva los archivos de pruebas, datos, aplicación y evaluación. Puedes agregar miembros privados a esas cinco clases.

## Ejecución y entrega

- Usa JDK 21 o 22 y Python 3.12. El Gradle Wrapper descarga la versión 8.14.3 en la primera ejecución.
- Ejecuta `sh ./gradlew run` para procesar el CSV. En Windows usa `gradlew.bat run`.
- Ejecuta `sh ./gradlew test` para ver fallos de JUnit y `python tools/calificar.py` para obtener la nota ponderada. En Windows usa `gradlew.bat test`.
- Haz **fork** del repositorio de la evaluación y clona tu fork. Si GitHub lo solicita, habilita **Actions** en tu fork. Después de cada `push`, abre **Actions → Calificación icc-pap-exa → ejecución del commit → Summary**. El resumen contiene la nota y el estado de cada caso.

GitHub Actions ejecuta las pruebas con Temurin 21. Gradle compila con `--release 21` también cuando usas JDK 22 en tu equipo.

## Rúbrica

| Criterio | Evidencia evaluada | Puntos |
|---|---|---:|
| Diseño creacional | Identidad compartida, acceso estático, constructor privado, dominios correctos e inmodificables | 2,00 |
| Diseño estructural | Registro básico, delegación condicional, auditoría de ambos resultados y copia inmodificable del historial | 2,50 |
| Diseño de comportamiento | Emisión tras una aceptación, silencio tras un rechazo, orden, suscripción sin duplicados y baja | 2,50 |
| Expresión regular | Casos del CSV, dominios, caracteres admitidos y validación completa con casos límite | 2,00 |
| Proceso completo | Coherencia entre decisiones, historial y eventos en la ejecución integrada | 1,00 |
| **Total** | **18 pruebas** | **10,00** |

Cada criterio se calcula como su máximo multiplicado por la fracción de pruebas aprobadas. La ejecución en el fork da retroalimentación automática. La entrega se valida contra la copia docente con las pruebas originales y la revisión de la implementación.
