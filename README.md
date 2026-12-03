# UNIAJC Logistics 

Proyecto práctico de Ingeniería de Software II. Motor de procesamiento de pedidos en **Java 17** (Maven + JUnit 5)
que combina cinco patrones GoF de comportamiento sin condicionales sobre el estado ni el tipo de envío.

Ejecutar
mvn test                                   # 25 pruebas unitarias
mvn -q compile exec:java -Dexec.mainClass=com.uniajc.logistics.Main


Patrones y dónde están
| Patrón | Paquete | Piezas clave |
|---|---|---|
| Chain of Responsibility | `chain` | `ValidadorPedido` (plantilla), `ValidadorStock`, `ValidadorFraude`, `ValidadorCobertura` |
| State | `state` | `EstadoPedido` (rechaza por defecto), 6 estados concretos, `ContextoEstado` |
| Strategy | `strategy` | `EstrategiaEnvio`, `EnvioEstandar`, `EnvioExpress`, `EnvioInternacional` (+ `ZonaGeografica`) |
| Observer | `observer` | `PublicadorEventos`, `PedidoObserver`, `EventoPedido`, `ClienteNotificador`, `BodegaListener`, `AuditoriaLogger` |
| Command | `command` | `ComandoPedido`, `ComandoAdministrativo`, `AplicarDescuentoCommand`, `CambiarDireccionCommand`, `HistorialComandos` |

`core/MotorProcesamientoPedidos` orquesta la validación y los comandos; `model/Pedido` es el contexto.


Diseño
- Sin ciclos entre paquetes: los estados reciben un `ContextoEstado`, las estrategias un `DatosEnvio` y los
  observadores un `EventoPedido`; ninguno depende de `Pedido`.
- `Pedido.cambiarEstado` es privado: la única forma de cambiar de estado es a través de las operaciones del ciclo de vida.
- Un pedido rechazado por la cadena de validación pasa a `Cancelado` (no puede pagarse).
- `BodegaListener` se suscribe solo a `EstadoPagado` (`pedido.agregarObservador(EstadoPagado.class, bodega)`).
- El historial de comandos es independiente por pedido.

Diagramas
Editables con draw.io (Diagrama de clases.XML, Diagrama secuencial.XML).
