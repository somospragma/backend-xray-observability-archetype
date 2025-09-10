# Backend X-Ray Observability Archetype

Arquetipo backend para estandarizar la implementación de observabilidad con AWS X-Ray y facilitar la integración de buenas prácticas de trazabilidad en microservicios.

## 📋 Descripción

Esta librería proporciona una implementación base y estandarizada de AWS X-Ray para microservicios Java, incluyendo:

- Configuración automática de X-Ray
- Anotaciones para trazabilidad automática (`@XRayTraced`)
- Servicio programático (`XRayService`)
- Filtros de trazabilidad HTTP
- Utilidades de correlación
- Reglas de muestreo predefinidas
- Integración completa con Spring Boot

## 🚀 Instalación

### Gradle
```gradle
dependencies {
    implementation 'com.pragma.observability:backend-xray-observability-archetype:0.0.1-SNAPSHOT'
}
```

### Maven
```xml
<dependency>
    <groupId>com.pragma.observability</groupId>
    <artifactId>backend-xray-observability-archetype</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

## ⚙️ Configuración

### 1. Variables de Entorno AWS
```bash
export AWS_REGION=us-east-1
export AWS_XRAY_TRACING_NAME=mi-microservicio
export AWS_XRAY_CONTEXT_MISSING=LOG_ERROR
```

### 2. Configuración Básica
```yaml
# application.yml
spring:
  application:
    name: mi-microservicio

aws:
  xray:
    enabled: true
```

### 3. Configuración Avanzada
```yaml
aws:
  xray:
    enabled: true
    sampling-rules-path: /custom-sampling-rules.json
    tracing-filter:
      enabled: true
      url-patterns:
        - "/api/*"
        - "/health"
      order: 1
    observability-filter:
      enabled: true
      url-patterns: ["/api/*"]
      order: 2
```

## 📖 Uso

### 1. Configuración Automática
```java
@SpringBootApplication
public class MiMicroservicioApplication {
    public static void main(String[] args) {
        SpringApplication.run(MiMicroservicioApplication.class, args);
    }
}
```

### 2. Trazabilidad con Anotaciones
```java
@Service
public class ProductoService {
    
    @XRayTraced("buscar-producto")
    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id);
    }
    
    @XRayTraced // Usa el nombre del método
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }
}
```

### 3. Trazabilidad Programática
```java
@Service
public class PedidoService {
    
    @Autowired
    private XRayService xrayService;
    
    public Pedido procesarPedido(Pedido pedido) {
        return xrayService.trace("procesar-pedido", () -> {
            xrayService.addAnnotation("pedido_id", pedido.getId());
            xrayService.addMetadata("cliente", pedido.getCliente());
            return pedidoRepository.save(pedido);
        });
    }
    
    public void enviarNotificacion(String email) {
        xrayService.traceVoid("enviar-email", () -> {
            emailService.enviar(email);
        });
    }
}
```

### 4. Correlación de IDs
```java
@RestController
public class ProductoController {
    
    @GetMapping("/api/productos/{id}")
    public ResponseEntity<Producto> obtenerProducto(@PathVariable Long id, HttpServletRequest request) {
        // Los correlation IDs se manejan automáticamente
        String transactionId = CorrelationUtils.getOrCreateTransactionId(request);
        return ResponseEntity.ok(productoService.buscarPorId(id));
    }
}
```

### 5. Deshabilitando Componentes
```properties
# Deshabilitar filtros específicos
aws.xray.tracing-filter.enabled=false
aws.xray.observability-filter.enabled=false

# Deshabilitar completamente X-Ray
aws.xray.enabled=false
```

## 🏗️ Arquitectura

### Componentes Principales

- **XRayAutoConfiguration**: Configuración automática de beans X-Ray
- **XRayTracingFilter**: Filtro para trazabilidad de requests HTTP
- **HttpObservabilityFilter**: Filtro adicional para observabilidad HTTP
- **XRayTracingAspect**: Aspecto AOP para `@XRayTraced`
- **XRayService**: Servicio para trazabilidad programática
- **CorrelationUtils**: Utilidades para manejo de correlation IDs

### Flujo de Trazabilidad

1. Request HTTP → `XRayTracingFilter`
2. Creación de segmento X-Ray
3. Propagación de contexto
4. Ejecución de lógica de negocio (con anotaciones o servicio)
5. Finalización y envío de traza

## 🔧 Requisitos

- Java 21+
- Spring Boot 3.3.0+
- AWS X-Ray Daemon (para desarrollo local)
- Permisos IAM para X-Ray

### Permisos IAM Requeridos
```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "xray:PutTraceSegments",
                "xray:PutTelemetryRecords",
                "xray:GetSamplingRules",
                "xray:GetSamplingTargets"
            ],
            "Resource": "*"
        }
    ]
}
```

## 🧪 Testing

```bash
# Ejecutar tests
./gradlew test

# Ejecutar con coverage
./gradlew test jacocoTestReport
```

## 📊 Monitoreo

Las trazas aparecerán en:
- AWS X-Ray Console
- CloudWatch ServiceMap
- AWS CloudWatch Insights

## 🤝 Contribución

1. Fork el proyecto
2. Crea una rama feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -am 'Agrega nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Crea un Pull Request

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para detalles.

## 🆘 Soporte

Para reportar bugs o solicitar nuevas funcionalidades, por favor crea un [issue](../../issues).

---

**Desarrollado por el equipo de Pragma** 🚀