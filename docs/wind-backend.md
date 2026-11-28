# Backend de viento

`GET /api/meteored/wind` consulta desde el servidor el endpoint público de
pronóstico de Open-Meteo para una grilla de 6 x 6 puntos sobre Tarija. El
nombre `/api/meteored` se conserva por compatibilidad con el endpoint previo;
**la fuente implementada es Open-Meteo, no Meteored**.

La respuesta contiene `provider`, atribución, enlaces de atribución/licencia,
unidades, zona horaria, convención de dirección, hora de consulta y `points`.
Cada punto incluye `latitude`, `longitude`, `windSpeed` en km/h,
`windDirectionDegrees` según la convención meteorológica “desde dónde viene el
viento” y `validTime` en `America/La_Paz`. Los errores de consulta o de formato
del proveedor responden HTTP 502; no se generan datos de sustitución.

El contrato de Open-Meteo permite mostrar viento, pero no equivale a integrar
Meteored. Open-Meteo requiere atribución visible junto a los datos y su API
gratuita está limitada a usos no comerciales. Para un uso comercial se debe
confirmar una suscripción/permiso compatible o integrar el proveedor Meteored
con la documentación y credenciales de la cuenta.

- [Documentación de la API](https://open-meteo.com/en/docs)
- [Términos de uso](https://open-meteo.com/en/terms)
- [Licencia y atribución](https://open-meteo.com/en/licence)
