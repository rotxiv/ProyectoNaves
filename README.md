# Proyecto Naves - Juego de Disparos

Juego interactivo de disparos desarrollado en Java con interfaz gráfica Swing. El jugador controla una nave que debe destruir naves enemigas mientras esquiva proyectiles enemigos.

## Descripción del Proyecto

**Proyecto Naves** es un videojuego educativo desarrollado como parte del curso de Sistemas Operativos. Implementa conceptos de:

- **Programación Concurrente**: Uso de hilos para el bucle de juego y manejo de eventos
- **Sincronización de Hilos**: Implementación de `ConcurrentLinkedQueue` para acceso seguro a estructuras compartidas
- **Gestión de Procesos**: Simulación de PCB (Process Control Block) para cada entidad del juego
- **Interfaces Gráficas**: Desarrollo de interfaces con Swing

## Características del Juego

### Mecánicas Principales
- **Control de Nave del Jugador**: Muévete con las teclas de dirección (↑↓←→)
- **Sistema de Disparos**: La nave del jugador dispara automáticamente (hasta 9 proyectiles simultáneos)
- **Enemigos**: 3 naves enemigas con movimientos y patrones de disparo distintos
- **Colisiones**: Sistema de detección de colisiones y daño
- **Puntuación**: Gana puntos al destruir enemigos y proyectiles
- **Salud**: Las naves tienen puntos de vida que disminuyen al recibir daño

### Entidades del Juego

| Tipo | Color | Descripción |
|------|-------|-------------|
| **Nave Usuario** | Verde | Nave controlada por el jugador |
| **Naves Enemigas** | Rojo | 3 naves con patrones de movimiento distintos |
| **Proyectiles Usuario** | Amarillo | Disparos del jugador hacia arriba |
| **Proyectiles Enemigos** | Naranja | Disparos de los enemigos en diferentes direcciones |

### Patrones de Movimiento

- **HORIZONTAL**: Movimiento de izquierda a derecha
- **VERTICAL**: Movimiento de arriba a abajo
- **LIBRE**: Movimiento controlado por el usuario

## Estructura del Proyecto

```
ProyectoNaves/
├── src/
│   ├── App.java              # Punto de entrada de la aplicación
│   ├── PanelPrincipal.java   # Ventana principal con botones de control
│   ├── GamePanel.java        # Panel de renderizado del juego
│   ├── Game.java             # Lógica principal del juego y planificador
│   ├── Modelo.java           # Entidades del juego (naves, proyectiles)
│   ├── PCB.java              # Process Control Block para cada entidad
│   └── GameListener.java     # Interfaz para eventos del juego
├── bin/                      # Archivos compilados
├── lib/                      # Dependencias externas
└── README.md                 # Este archivo
```

### Archivos Clave

- **`App.java`**: Punto de entrada que instancia `PanelPrincipal`
- **`PanelPrincipal.java`**: Ventana principal con botones "Iniciar Juego" y "Terminar Juego"
- **`Game.java`**: Implementa el bucle de juego, planificador de tareas y detección de colisiones
- **`GamePanel.java`**: Renderiza todos los elementos visuales y maneja entrada del teclado
- **`Modelo.java`**: Define las propiedades y comportamiento de cada entidad
- **`PCB.java`**: Simula un bloque de control de proceso para gestionar la ejecución de entidades

## Controles

| Tecla | Acción |
|-------|--------|
| **↑** | Mover nave hacia arriba |
| **↓** | Mover nave hacia abajo |
| **←** | Mover nave hacia la izquierda |
| **→** | Mover nave hacia la derecha |

## Requisitos del Sistema

- **Java**: OpenJDK 11 o superior (probado con OpenJDK 24)
- **SO**: Windows, macOS, Linux (cualquier sistema con JVM)
- **RAM**: Mínimo 256 MB

## Ejecución

### Compilar el Proyecto

```bash
javac -d bin src/*.java
```

### Ejecutar la Aplicación

```bash
java -cp bin App
```
Tambien puedes usar, en la carpeta que contenga el archivo ProyectoNaves.jar.

```bash
java -jar ProyectoNaves.jar
```

## Objetivos del Juego

### Ganar
- Destruye todas las naves enemigas sin perder tu propia nave

### Perder
- Tu nave es destruida por proyectiles enemigos

## Características Técnicas Implementadas

### Concurrencia
- ✅ Uso de `ConcurrentLinkedQueue` para acceso thread-safe a entidades
- ✅ Hilo dedicado para el bucle de juego
- ✅ Hilo AWT para renderizado y entrada del usuario
- ✅ Sincronización de acceso a estructuras compartidas

### Gestión de Procesos
- ✅ Implementación de PCB para cada entidad del juego
- ✅ Cola de planificación FIFO
- ✅ Control de tiempo de ejecución por PCB

### Física del Juego
- ✅ Detección de colisiones por rectángulos (AABB)
- ✅ Sistema de daño y salud
- ✅ Límites de área de juego
- ✅ Movimiento suave de entidades

## Decisiones de Diseño

### ConcurrentLinkedQueue
Se utilizó `ConcurrentLinkedQueue` en lugar de `LinkedList` sincronizada para:
- Mejor rendimiento en operaciones no bloqueantes
- Evitar condiciones de carrera entre el hilo del juego y AWT
- Simplificar el código sin necesidad de bloques `synchronized` explícitos

### Patrón PCB
Cada entidad del juego está asociada con un PCB que almacena:
- Referencia al modelo
- Último tiempo de ejecución
- Retardo entre ejecuciones
- Estado de la entidad

### Separación de Responsabilidades
- `Game.java`: Lógica de juego y planificación
- `GamePanel.java`: Renderizado y entrada
- `Modelo.java`: Datos y comportamiento de entidades

## Posibles Mejoras Futuras

- [ ] Agregar enemigos adicionales con comportamientos más complejos
- [ ] Sistema de power-ups y bonificaciones
- [ ] Niveles de dificultad progresivos
- [ ] Sonidos y música de fondo
- [ ] Tabla de puntuaciones
- [ ] Mejora de gráficos con animaciones
- [ ] Modo multijugador
- [ ] Guardado de partidas

## Solución de Problemas

### Excepción NullPointerException
**Problema**: `Cannot invoke "Modelo.getTipo()" because "m" is null`
**Solución**: Se implementó validación de modelos nulos en el renderizado y se sincronizó el acceso a la cola de PCBs.

### Naves saliéndose del área de juego
**Problema**: Las naves se movían fuera del `GamePanel`
**Solución**: Se corrigieron los límites de movimiento vertical pasando `getHeight()` en lugar de `getWidth()`

## Autor

Proyecto desarrollado como parte del curso de Sistemas Operativos

## Licencia

Proyecto educativo - Uso libre para propósitos académicos
