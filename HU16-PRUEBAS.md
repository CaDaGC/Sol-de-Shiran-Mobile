# HU16 — Historial de pedidos (solo móvil)

Base: `funcionalidad/hu15-carrito-y-pedidos`, commit `a741e32`. Los cambios quedan sin commit para guardarlos manualmente en una rama HU16. No se modifican el backend, la web, los puertos ni las dependencias.

## Qué incluye

- Pantalla **Mis pedidos**, accesible desde Inicio y la barra inferior.
- Código, restaurante, fecha/hora, cabaña, importe, estado del pedido y pago presencial. Los pedidos rechazados muestran el motivo cuando la API lo devuelve.
- Consulta del usuario de la sesión, actualización y páginas de 20 registros.
- Historial disponible aunque ya no haya una estadía activa.
- Carga, historial vacío, errores y reintento. Si falla una actualización, se identifica la información de la última consulta; no se inventa una lista vacía.
- Un 401 solicita iniciar sesión; un 403 mantiene la sesión y muestra el error.

No incluye seguimiento en tiempo real, detalle de productos ni acciones sobre pedidos: corresponden a la HU17 y otras historias. No añade almacenamiento offline del historial.

## Requisito del servidor

El backend que ya ejecutes debe incluir HU16 y publicar mediante su Gateway:

```text
GET /api/pedidos/usuario/{idUsuario}?pagina=0&tamanio=20
Authorization: Bearer <token del cliente>
```

Se verificó el contrato en la rama `funcionalidad/hu16-historial-pedidos` de `CaDaGC/Sol-de-Shiran`. La app toma el ID de la sesión; el servidor autoriza la propiedad del historial. La respuesta contiene `pedidos`, `pagina`, `tamanio`, `totalElementos`, `totalPaginas`, `primera` y `ultima`. No basta ejecutar un backend que solo tenga HU15.

## Ejecutar y probar

1. Abre esta carpeta `Sol-de-Shiran-Mobile` en Android Studio. Mantén encendidos tus servicios existentes con HU16.
2. Selecciona un emulador y ejecuta `androidApp`. La URL de desarrollo existente es `http://10.0.2.2:8061`; apunta al Gateway de la PC desde el emulador. No es una dirección para un teléfono físico.
3. Inicia sesión con una cuenta CLIENTE. Entra en **Mis pedidos** desde el botón de Inicio o la barra inferior. Comprueba restaurante, fecha, total y estado contra los pedidos de ese cliente.
4. Con una cuenta sin pedidos, debe aparecer **Aún no tienes pedidos**, sin error.
5. Para crear datos reales, usa el flujo existente: estadía con check-in activo → restaurante → carta → carrito → enviar. Regresa a Mis pedidos y pulsa **Actualizar**. El pedido nuevo debe aparecer sin duplicados y con el importe confirmado por el servidor.
6. Para revisar el historial tras la estadía, usa un cliente con pedidos anteriores y sin check-in vigente: Mis pedidos debe seguir habilitado.
7. Desconecta la red o detén tu Gateway durante una consulta y pulsa Actualizar. Debe mostrarse el error y Reintentar. Restablece la conexión y reintenta. Si ya había una consulta, sus tarjetas se conservan con un aviso de que no se han actualizado.
8. Si tienes más de 20 pedidos, comprueba Siguiente y Anterior, el indicador de página y sus límites.
9. Cierra sesión y entra con otro cliente. El historial debe corresponder al nuevo usuario. Con un token vencido, vuelve al inicio de sesión; un rechazo 403 no debe cerrar la sesión.

Para un teléfono físico, la configuración de seguridad de red de debug del proyecto actualmente permite HTTP únicamente a localhost y al host del emulador. Puedes conectar el teléfono por USB y usar:

```powershell
adb reverse tcp:8061 tcp:8061
.\gradlew.bat :androidApp:assembleDebug '-Psolshiran.apiUrl=http://127.0.0.1:8061' --no-configuration-cache
```

Usar una IP por HTTP necesita una configuración de seguridad de red apropiada; cambiarla queda fuera de HU16. También se puede utilizar la URL HTTPS de un servidor ya publicado mediante la misma propiedad. Ninguna de estas opciones despliega el backend en la nube.

## Pruebas automatizadas

Desde la raíz de este proyecto, con JDK 21 y el SDK configurados:

```powershell
.\gradlew.bat :shared:testAndroidHostTest :androidApp:assembleDebug --no-configuration-cache
```

Las pruebas nuevas verifican URL/ID/token/paginación, importes en céntimos, respuesta vacía, errores HTTP y de red, sesión, reintento de la página fallida y cancelación de una consulta anterior. Se incluyen en `commonTest` y se ejecutan con las pruebas existentes. Las pruebas iOS requieren macOS/Xcode.

APK de debug: `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.

Resultado de esta entrega: 44 pruebas correctas y APK compilado. Se revisó la pantalla en el emulador con un servidor temporal simulado conforme al contrato, incluyendo acceso sin estadía activa. El APK final conserva la URL original `http://10.0.2.2:8061`. No se ejecutaron pedidos reales ni se verificó una integración completa contra tu backend en esta entrega.
