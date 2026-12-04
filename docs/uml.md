# Contratos UML

Paquete `edu.ups.pap.exa`. Las interfaces y los registros de datos vienen implementados.

## Configuración

```mermaid
classDiagram
    class ConfiguracionRegistro {
        -ConfiguracionRegistro()
        +obtenerInstancia() ConfiguracionRegistro$
        +dominiosPermitidos() Set~String~
    }
    class RegistroCorreo
    RegistroCorreo ..> ConfiguracionRegistro : consulta
```

## Flujo de solicitudes

```mermaid
classDiagram
    direction TB
    class Registro {
        <<interface>>
        +registrar(Solicitud solicitud) boolean
    }
    class RegistroBase {
        +RegistroBase()
        +registrar(Solicitud solicitud) boolean
    }
    class RegistroCorreo {
        +RegistroCorreo(Registro siguiente)
        +registrar(Solicitud solicitud) boolean
    }
    class RegistroAuditoria {
        +RegistroAuditoria(Registro siguiente)
        +registrar(Solicitud solicitud) boolean
        +historial() List~Intento~
    }
    Registro <|.. RegistroBase
    Registro <|.. RegistroCorreo
    Registro <|.. RegistroAuditoria
    RegistroCorreo --> Registro : siguiente
    RegistroAuditoria --> Registro : siguiente
```

## Notificaciones y datos

```mermaid
classDiagram
    direction TB
    class ServicioRegistro {
        +ServicioRegistro(Registro registro)
        +suscribir(OyenteRegistro oyente) void
        +desuscribir(OyenteRegistro oyente) void
        +registrar(Solicitud solicitud) boolean
    }
    class OyenteRegistro {
        <<interface>>
        +alAceptar(Solicitud solicitud) void
    }
    class Registro {
        <<interface>>
        +registrar(Solicitud solicitud) boolean
    }
    class Solicitud {
        <<record>>
        +codigo() String
        +correo() String
    }
    class Intento {
        <<record>>
        +codigo() String
        +aceptada() boolean
    }
    Registro <|.. ServicioRegistro
    ServicioRegistro --> Registro : usa
    ServicioRegistro --> OyenteRegistro : notifica
    OyenteRegistro ..> Solicitud : recibe
```

`RegistroAuditoria.historial()` devuelve registros `Intento` con el código de la solicitud y el resultado.
