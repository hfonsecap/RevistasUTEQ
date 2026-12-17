# Revistas Científicas UTEQ – Práctica API REST (Kotlin)

Aplicación Android nativa en **Kotlin** que consume los servicios web REST de la Universidad Técnica Estatal de Quevedo (`https://revistas.uteq.edu.ec/ws/`) para mostrar **revistas**, **ediciones** y **artículos científicos**, con navegación dinámica entre tres pantallas.

## Objetivos de aprendizaje
- **Consumo REST:** obtener datos JSON de servidores remotos con Volley.
- **Listas dinámicas:** mostrar tarjetas reutilizables con RecyclerView y adaptadores.
- **Lectura de documentos:** abrir la galerada HTML en un WebView seguro y descargar el PDF con DownloadManager.

## Tecnologías
| Librería | Uso |
|---|---|
| Volley 1.2.1 | Peticiones GET asíncronas, cola única, reintentos y manejo de errores |
| Glide 4.16.0 | Carga de portadas con caché y *placeholders* |
| RecyclerView 1.4.0 | Listas con reciclaje de vistas y adaptadores independientes |
| Material 3 / AppCompat | Tema institucional sin ActionBar, `MaterialCardView` y botones delineados |

## Menú lateral (Tema 8)
Una sola `MainActivity` con `DrawerLayout`, `MaterialToolbar`, `NavigationView` y `NavHostFragment`. Los destinos están en `res/navigation/nav_graph.xml` y las opciones en `res/menu/drawer_menu.xml`.

| Opción | Pantalla |
|---|---|
| Inicio | Foto, nombre y carrera |
| Clientes | Clientes → Lista de clientes → Detalle del cliente. Datos de ejemplo en `Clientes.kt` |
| Productos | Pantalla informativa |
| Noticias / Videos UTEQ | Listas leídas de `assets/noticias.json` y `assets/videos.json` |
| Revistas UTEQ | Lista del servicio web (`RevistasFragment`) |
| YouTube / Facebook / TikTok UTEQ | Botón que abre la página oficial con un Intent |

Todos los apartados tienen la flecha ← para regresar sin usar el gesto del teléfono. En Inicio el menú se abre con ☰ a la izquierda; en los demás apartados, con el ☰ de la derecha. El botón Atrás cierra primero el menú si está abierto.

## Arquitectura de navegación de revistas
```
RevistasFragment ──journal_id──▶ IssuesActivity ──issue_id──▶ PubsActivity ──▶ HtmlActivity (WebView)
                                                                         └──▶ DownloadManager (PDF)
```

| Entidad | ID | Parámetro recibido | Endpoint | Adaptador |
|---|---|---|---|---|
| Revista | `journal_id` | — (inicio) | `journals.php` | `RevistaAdapter` |
| Edición | `issue_id` | `j_id` | `issues.php?j_id=` | `IssueAdapter` |
| Publicación | `publication_id` | `i_id` | `pubs.php?i_id=` | `PublicacionAdapter` |

Patrón de consumo: **API REST → cadena JSON → modelo Kotlin → adaptador (ViewHolder) → RecyclerView**.

## Estructura
```
app/src/main/
├── AndroidManifest.xml          # Permiso INTERNET y Activities
├── java/ec/edu/uteq/revistas/
│   ├── Revista.kt · Issue.kt · Publicacion.kt   # Modelos (data class + desde(JSONObject))
│   ├── Api.kt                   # RequestQueue única de Volley + mensajes de error
│   ├── Pantalla.kt              # Configuración común de la lista (RecyclerView + insets)
│   ├── Enlaces.kt               # Validación de dominio HTTPS y descarga de PDF
│   ├── RevistaAdapter.kt · IssueAdapter.kt · PublicacionAdapter.kt
│   ├── MainActivity.kt · Fragments.kt · Clientes.kt · EnlacesFragment.kt · RevistasFragment.kt
│   ├── IssuesActivity.kt · PubsActivity.kt
│   └── HtmlActivity.kt          # Visor HTML (JavaScript y acceso a archivos deshabilitados)
└── res/
    ├── layout/activity_lista.xml               # Pantalla compartida por ediciones y artículos
    ├── layout/item_revista.xml · item_issue.xml · item_pub.xml
    └── values/styles.xml                       # Tema UTEQ (verde #17623B, dorado #C7A30A)
```

## Manejo de errores
`Api.kt` clasifica las fallas de red (tiempo agotado, sin conexión, 401/403, error del servidor, JSON inválido) y muestra un mensaje en la parte superior de la lista. Al tocar **“Tocar para reintentar”** se vuelve a llamar a `cargar()`.

## Seguridad de enlaces
- Solo se aceptan URL `https://revistas.uteq.edu.ec`.
- El PDF se descarga convirtiendo `/article/view/` en `/article/download/` y se guarda en la carpeta de descargas de la app.
- El visor HTML no permite JavaScript ni acceso a archivos y bloquea la navegación fuera del dominio permitido.

## Capturas
### Menú lateral
| Inicio | Menú lateral | Productos |
|---|---|---|
| <img src="capturas/01_inicio.png" width="230" alt="Inicio"> | <img src="capturas/02_menu_lateral.png" width="230" alt="Menú lateral"> | <img src="capturas/13_productos.png" width="230" alt="Productos"> |

### Clientes
| Clientes | Lista de clientes | Detalle del cliente |
|---|---|---|
| <img src="capturas/03_clientes.png" width="230" alt="Clientes"> | <img src="capturas/04_lista_clientes.png" width="230" alt="Lista de clientes"> | <img src="capturas/05_detalle_cliente.png" width="230" alt="Detalle del cliente"> |

### Redes sociales
| YouTube | Facebook | TikTok |
|---|---|---|
| <img src="capturas/06_youtube.png" width="230" alt="YouTube"> | <img src="capturas/07_facebook.png" width="230" alt="Facebook"> | <img src="capturas/08_tiktok.png" width="230" alt="TikTok"> |

### Noticias, videos y revistas
| Noticias UTEQ | Videos UTEQ | Revistas UTEQ |
|---|---|---|
| <img src="capturas/09_noticias.png" width="230" alt="Noticias UTEQ"> | <img src="capturas/14_videos.png" width="230" alt="Videos UTEQ"> | <img src="capturas/10_revistas.png" width="230" alt="Revistas UTEQ"> |

| Ediciones | Artículos | Artículo en HTML |
|---|---|---|
| <img src="capturas/11_ediciones.png" width="230" alt="Ediciones"> | <img src="capturas/12_articulos.png" width="230" alt="Artículos"> | <img src="capturas/15_articulo_html.png" width="230" alt="Artículo en HTML"> |

## Ejecución
1. Abrir el proyecto en Android Studio (AGP 9.5, Gradle 9.6).
2. Sincronizar Gradle para descargar las dependencias.
3. Ejecutar en un emulador o dispositivo con Internet (Android 7.0 / API 24 o superior).

---
Universidad Técnica Estatal de Quevedo · Aplicaciones Móviles · Unidad 2
