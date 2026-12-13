# Taller 4 - POO: SPOOtify

## Descripción del proyecto

Este proyecto corresponde al Taller 4 de Programación Orientada a Objetos.

El programa implementa un reproductor de audio local llamado SPOOtify. La aplicación permite cargar una biblioteca de canciones y episodios de podcast desde un archivo de texto, buscar y reproducir audios, crear playlists, seleccionar modos de reproducción, aplicar presets de ecualización y consultar estadísticas de escucha.

La interfaz gráfica está desarrollada con Java Swing y la reproducción de sonido utiliza la biblioteca estándar `javax.sound.sampled`.

## Integrante
* David Villalobos -21.646.173-8
* HitoriDakeno - ICCI - GitHub: [HitoriDakeno](https://github.com/HitoriDakeno)

## Estructura del proyecto

```text
Taller04/
├── src/
│   ├── primordium/
│   │   ├── App.java
│   │   ├── ISistema.java
│   │   ├── SistemaImpl.java
│   │   ├── ReproductorAudio.java
│   │   └── Estadisticas.java
│   │
│   ├── domain/
│   │   ├── Audio.java
│   │   ├── Cancion.java
│   │   ├── Podcast.java
│   │   ├── EpisodioPodcast.java
│   │   ├── ListaReproduccion.java
│   │   ├── AudioFactory.java
│   │   └── EcualizadorFactory.java
│   │
│   ├── strategy/
│   │   ├── EstrategiaReproduccion.java
│   │   ├── ReproduccionNormal.java
│   │   ├── ReproduccionAleatoria.java
│   │   ├── ReproduccionPorDuracion.java
│   │   ├── EcualizadorStrategy.java
│   │   └── EcualizadorBandas.java
│   │
│   ├── visitor/
│   │   ├── VisitorAudio.java
│   │   └── VisitorEstadisticas.java
│   │
│   └── gui/
│       ├── VentanaPrincipal.java
│       ├── PanelBiblioteca.java
│       ├── PanelPlaylists.java
│       ├── PanelReproductor.java
│       ├── PanelEcualizador.java
│       ├── PanelWrapped.java
│       ├── PanelPortada.java
│       └── PanelVisualizador.java
│
├── sonidos/
├── portadas/
├── biblioteca.txt
├── DiagramaClases.pdf
└── README.md
```

## Paquetes principales

* `primordium`: contiene la clase principal, la interfaz del sistema, su implementación, el reproductor de audio y las estadísticas.
* `domain`: contiene las clases que representan los audios, canciones, podcasts, episodios y listas de reproducción. También incluye las fábricas utilizadas para crear audios y presets.
* `strategy`: contiene las estrategias de reproducción y las estrategias de ecualización.
* `visitor`: contiene la interfaz Visitor y su implementación para calcular estadísticas.
* `gui`: contiene la ventana principal y los paneles de la interfaz gráfica.

## Clases principales

### App.java

Es la clase principal del programa. Contiene el método `main`, carga `biblioteca.txt`, configura la apariencia de Swing y abre la ventana principal.

### ISistema.java

Define las operaciones que la interfaz gráfica puede solicitar al sistema, separando la GUI de la implementación de la lógica.

### SistemaImpl.java

Es la clase encargada de administrar el funcionamiento general del reproductor. Utiliza el patrón Singleton y se encarga de:

* Mantener la biblioteca de audios, las canciones, los podcasts y las playlists.
* Crear audios mediante `AudioFactory`.
* Reproducir canciones y episodios.
* Administrar la cola de canciones de una playlist.
* Cambiar el modo de reproducción y el preset de ecualización.
* Registrar reproducciones, saltos y tiempo escuchado.
* Detectar el término de un audio y avanzar al siguiente episodio del podcast cuando corresponde.

### Audio.java, Cancion.java y EpisodioPodcast.java

`Audio` es la clase abstracta que representa un elemento reproducible. `Cancion` y `EpisodioPodcast` heredan de ella y entregan la información específica de cada tipo de audio.

### Podcast.java y ListaReproduccion.java

`Podcast` agrupa sus episodios y los mantiene ordenados por número. `ListaReproduccion` almacena canciones; no permite agregar episodios de podcast.

### ReproductorAudio.java

Se encarga de abrir y reproducir los archivos de sonido mediante `Clip`. También permite pausar, reanudar, detener, cambiar el ecualizador conservando la posición y calcular los decibeles de una ventana de muestras compatible.

### Estadisticas.java y VisitorEstadisticas.java

`Estadisticas` registra reproducciones, saltos y tiempo escuchado. `VisitorEstadisticas` recorre los audios para obtener la canción más escuchada, la más saltada, el artista más escuchado y la cantidad de canciones distintas reproducidas.

### Paneles de la GUI

* `PanelBiblioteca`: muestra y filtra los audios, permite reproducirlos y agregar canciones a playlists.
* `PanelPlaylists`: permite crear, visualizar, completar, eliminar canciones y reproducir playlists.
* `PanelReproductor`: muestra el audio actual, su portada, el progreso, los controles y el visualizador.
* `PanelEcualizador`: permite seleccionar los presets y visualizar los valores de graves, medios y agudos.
* `PanelWrapped`: presenta las estadísticas de escucha.
* `PanelPortada`: carga y dibuja la portada del audio o una imagen predeterminada.
* `PanelVisualizador`: dibuja el historial reciente de decibeles.

## Requisitos

* Java JDK 17 o superior.
* Eclipse IDE o un entorno compatible con proyectos Java.
* No se requieren librerías externas adicionales.
* Los archivos WAV e imágenes deben estar en las carpetas indicadas por `biblioteca.txt`.

## Instrucciones de ejecución

### 1. Clonar el repositorio

Abrir una terminal y ejecutar:

```bash
git clone https://github.com/HitoriDakeno/Taller04.git
```

Luego, ingresar a la carpeta del proyecto `Taller04`.

### 2. Importar el proyecto en Eclipse

1. Abrir Eclipse.
2. Seleccionar `File > Import`.
3. Elegir `General > Existing Projects into Workspace`.
4. Seleccionar la carpeta `Taller04`.
5. Finalizar la importación.

### 3. Verificar los recursos

Comprobar que los siguientes elementos estén en la raíz del proyecto:

* `biblioteca.txt`
* La carpeta `sonidos/` con los archivos WAV.
* La carpeta `portadas/` con las imágenes PNG o JPG.

Las rutas escritas en `biblioteca.txt` son relativas a la carpeta raíz del proyecto.

### 4. Ejecutar el programa

1. Abrir `src/primordium/App.java`.
2. Hacer clic derecho sobre el archivo.
3. Seleccionar `Run As > Java Application`.
4. Se abrirá la ventana principal con las pestañas Biblioteca, Playlists, Reproductor, Ecualizador y Wrapped.

## Archivo de entrada

### biblioteca.txt

Contiene la biblioteca inicial de canciones y episodios de podcast. Cada línea representa un audio y sus campos están separados por punto y coma (`;`).

Formato para una canción:

```text
cancion;titulo;artista;genero;rutaSonido;rutaPortada
```

Formato para un episodio de podcast:

```text
podcast;tituloEpisodio;nombrePodcast;numeroEpisodio;rutaSonido;rutaPortada
```

Ejemplo:

```text
cancion;Sintonía A;SPOOtify Demo;Instrumental;sonidos/sintonia_a.wav;portadas/portada_canciones.png
podcast;Episodio 1 - Introducción;POO Cast;1;sonidos/podcast_episodio1.wav;portadas/portada_podcast.png
```

Los archivos de sonido y las portadas se agregan manualmente en sus respectivas carpetas. Para incorporar otro audio se copia el archivo en `sonidos/` o `portadas/` y se agrega una línea con sus rutas a `biblioteca.txt`.

El proyecto incluye señales de audio sintéticas y portadas creadas como recursos de prueba originales. No corresponden a canciones comerciales ni utilizan grabaciones de terceros. Pueden reemplazarse por recursos propios o de dominio público, manteniendo las rutas actualizadas.

## Funcionamiento del programa

La aplicación cuenta con las siguientes pestañas:

1. **Biblioteca:** muestra canciones y episodios cargados desde el archivo, permite buscar por título, artista, género o nombre del podcast y reproducir el audio seleccionado.
2. **Playlists:** permite crear distintas listas, agregar o eliminar canciones y reproducir la lista seleccionada. Los episodios de podcast no se agregan a playlists.
3. **Reproductor:** muestra la portada, información del audio, barra de progreso, visualizador de decibeles y controles de reproducción.
4. **Ecualizador:** contiene los presets Flat, Bass Boost, High Boost, Vocal, Clásica, Jazz, Pop y Rock. Los valores de las tres bandas se muestran mediante sliders verticales.
5. **Wrapped:** presenta los minutos reproducidos, la canción más escuchada, la canción más saltada, el artista más escuchado y la cantidad de canciones distintas reproducidas.

Los episodios de un podcast se reproducen en orden numérico. Al terminar el último episodio, el reproductor vuelve al primero del mismo podcast.

Los modos de reproducción disponibles para playlists son Normal, Aleatorio y Según duración. Al cambiar el modo durante una playlist, se reorganizan las canciones que todavía no se han reproducido.

## Patrones y conceptos de POO utilizados

### Herencia

Se utiliza la clase abstracta `Audio`, de la cual heredan `Cancion` y `EpisodioPodcast`. De esta manera, ambos tipos comparten la información y el comportamiento general de un audio reproducible.

### Interfaces

Se utilizan `ISistema`, `EstrategiaReproduccion`, `EcualizadorStrategy` y `VisitorAudio` para definir comportamientos y separar responsabilidades.

### Singleton

`SistemaImpl` implementa Singleton mediante un constructor privado y el método estático `getInstancia()`, permitiendo utilizar una única instancia del sistema.

### Factory

`AudioFactory` crea canciones y episodios a partir de los campos leídos desde `biblioteca.txt`. `EcualizadorFactory` construye la lista de presets disponibles.

### Strategy

Las clases `ReproduccionNormal`, `ReproduccionAleatoria` y `ReproduccionPorDuracion` implementan distintas formas de ordenar las canciones pendientes. `EcualizadorBandas` implementa la estrategia de procesamiento de las tres bandas de audio.

### Visitor

`VisitorAudio` define las visitas para canciones y episodios. `VisitorEstadisticas` utiliza este patrón para calcular estadísticas sin incorporar esos cálculos en las clases de dominio.

### Colecciones

Se utilizan principalmente `ArrayList` para mantener la biblioteca, las canciones, los podcasts, las playlists, los episodios, las estrategias y los registros estadísticos.

## Testeo

Para comprobar el funcionamiento del programa, se recomienda probar las siguientes situaciones:

* Carga de canciones y episodios desde `biblioteca.txt`.
* Archivo de biblioteca inexistente o líneas con cantidad incorrecta de campos.
* Rutas de sonido inexistentes y archivos WAV no compatibles.
* Portadas inexistentes o con formato no válido.
* Búsqueda por título, artista, género y nombre del podcast.
* Creación de varias playlists y rechazo de nombres vacíos o repetidos.
* Intentar agregar un podcast a una playlist.
* Agregar, eliminar y reproducir canciones de una playlist.
* Reproducción, pausa, reanudación, siguiente y anterior.
* Cambio entre los modos Normal, Aleatorio y Según duración.
* Cambio de preset durante la reproducción y mientras el audio está pausado.
* Reproducción automática de episodios y retorno al primer episodio.
* Actualización de la barra de progreso y el visualizador de decibeles.
* Cálculo de las estadísticas Wrapped después de escuchar y saltar canciones.

## Diagrama de clases

El proyecto incluye `DiagramaClases.pdf` en la raíz del repositorio. El diagrama representa las clases principales, sus atributos, operaciones y las relaciones de herencia, implementación, asociación y dependencia utilizadas en el proyecto.