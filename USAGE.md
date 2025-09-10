# Uso de la Librería X-Ray Observability

## 📦 Publicar en Local

```bash
# Publicar en repositorio Maven local
./gradlew publishToMavenLocal

# Verificar publicación
ls ~/.m2/repository/com/pragma/observability/backend-xray-observability-archetype/
```

## 🔧 Usar en Otro Microservicio

### 1. Agregar Dependencia

**Gradle:**
```gradle
dependencies {
    implementation 'com.pragma.observability:backend-xray-observability-archetype:0.0.1-SNAPSHOT'
}
```

**Maven:**
```xml
<dependency>
    <groupId>com.pragma.observability</groupId>
    <artifactId>backend-xray-observability-archetype</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

### 2. Configuración Mínima

```yaml
# application.yml
spring:
  application:
    name: mi-microservicio

aws:
  xray:
    enabled: true
```

### 3. Uso en Código

```java
@Service
public class MiServicio {
    
    @Autowired
    private XRayService xrayService;
    
    @XRayTraced("operacion-negocio")
    public String procesarDatos(String input) {
        return "procesado: " + input;
    }
    
    public void operacionCompleja() {
        xrayService.trace("operacion-compleja", () -> {
            // lógica de negocio
            xrayService.addAnnotation("status", "success");
            return "resultado";
        });
    }
}
```

## 🚀 Comandos Útiles

```bash
# Limpiar y publicar
./gradlew clean publishToMavenLocal

# Ver dependencias publicadas
./gradlew dependencies --configuration runtimeClasspath
```