# Pruebas de Miner's Enchants

## 1. Pruebas automáticas (GameTest)

```sh
./gradlew runGameTestServer
```

Tiene que terminar con `All 16 required tests passed :)`. Un jugador simulado en supervivencia pica con
`ServerPlayerGameMode#destroyBlock`, la misma llamada en la que acaba un clic real. Así se ejecutan de verdad
BreakEvent, el desgaste de la herramienta, las tablas de botín, Fortune/Silk Touch y el modificador de Smelting Touch.

| Test | Qué comprueba |
| --- | --- |
| `enchantmentDefinitions` | Niveles, Smelting Touch incompatible con Silk Touch y compatible con Fortune, tags de obtención, que no sea tesoro, que no esté en el equipo de mobs, y los items admitidos. |
| `veinMinerLevel1/2/3BreaksUpTo8/16/32` | Con más menas que el límite, rompe exactamente 8, 16 y 32. Cada una suelta su botín y gasta 1 de durabilidad. |
| `veinMinerNeedsSneaking` | Sin agacharse, solo rompe el bloque picado. |
| `veinMinerNeedsCorrectTool` | Un pico de madera en hierro no activa la veta ni suelta nada. |
| `veinMinerFollowsDiagonalsOfSameBlockOnly` | Sigue las diagonales, no rompe otra mena distinta pegada ni menas sin conexión. |
| `veinMinerWithFortune` | Fortune III sobre 32 menas de carbón da más de 32 carbones. |
| `veinMinerWithSilkTouch` | Silk Touch: 8 bloques de mena, ningún hierro en bruto. |
| `veinMinerStopsBeforeToolBreaks` | Un pico con 4 usos rompe 3 bloques y se queda con 1 uso, sin romperse. |
| `veinMinerRespectsCancelledBreakEvents` | Si otro mod cancela el BreakEvent de un bloque, ese bloque se queda y el resto se rompe. |
| `smeltingTouchIron/Gold/Copper` | Hierro → 1 lingote, oro de pizarra profunda → 1 lingote, cobre → 2-5 lingotes, sin material en bruto. |
| `smeltingTouchLeavesUnsmeltableDrops` | La mena de diamante sigue soltando 1 diamante (no hay receta de horno). |
| `smeltingTouchWithVeinMinerAndFortune` | Veta de 32 menas de hierro con Fortune III: todo fundido y más de 32 lingotes. |

## 2. Pruebas manuales

Preparación: `./gradlew runClient`, un mundo en creativo con trucos, y cambia a `/gamemode survival` para picar.

```
/give @s minecraft:diamond_pickaxe[enchantments={levels:{"miningenchants_sf:vein_miner":3}}]
/give @s minecraft:diamond_pickaxe[enchantments={levels:{"miningenchants_sf:smelting_touch":1,"minecraft:fortune":3}}]
/give @s minecraft:enchanted_book[stored_enchantments={levels:{"miningenchants_sf:vein_miner":1}}]
```

### 2.1 Vein Miner

- [ ] Agachado, pica una veta natural de hierro (o una hecha con `/fill`). Se rompe entera o hasta el límite del nivel.
- [ ] Sin agacharte, solo se rompe un bloque.
- [ ] Con `require_sneaking = false` en la config, se activa sin agacharte.
- [ ] Cambia los límites en la config (p. ej. `max_blocks_level_1 = 3`), recarga el mundo y compruébalo.
- [ ] `blocked_blocks = ["minecraft:diamond_ore"]`: el diamante ya no se pica en veta.
- [ ] `allowed_blocks = ["#minecraft:logs"]` con un pico: los troncos siguen sin romperse en veta, porque el pico
      no es la herramienta correcta. Es lo esperado.
- [ ] Con un pico casi roto, se detiene y el pico no se rompe.
- [ ] Los drops y la experiencia de cada bloque aparecen en su posición.
- [ ] El sonido y las partículas de romper bloque se ven bien (esto no lo cubren los tests).
- [ ] Rendimiento: una veta de 32 bloques no produce tirones.

### 2.2 Smelting Touch

- [ ] Hierro, oro y cobre (normales y de pizarra profunda) sueltan lingotes.
- [ ] Oro del Nether: sigue soltando pepitas (no hay receta de horno para las pepitas).
- [ ] Carbón, diamante, esmeralda, lapislázuli y redstone: sin cambios.
- [ ] Con Fortune III salen más lingotes de media.
- [ ] En el yunque no se puede combinar con Silk Touch.
- [ ] En un bloque que no es mena (p. ej. arena con una pala encantada), no funde nada: solo afecta a menas.

### 2.3 Obtención

- [ ] Mesa de encantamientos: con 15 estanterías, salen alguna vez en picos (Vein Miner) y en hachas/palas (Smelting Touch).
- [ ] Cofres: `/loot give @s loot minecraft:chests/abandoned_mineshaft` varias veces; salen libros con ellos.
- [ ] Pesca: pesca con suerte del mar hasta sacar libros encantados.
- [ ] Aldeanos: bibliotecarios que ofrezcan los libros.

### 2.4 Protecciones (Open Parties and Claims)

`./gradlew runClient -Pinclude_opac=true`

- [ ] Reclama un chunk con otra cuenta (o en un servidor, `runServer -Pinclude_opac=true`) y pon una veta que cruce el borde.
- [ ] Como jugador sin permiso, pica la parte no reclamada con Vein Miner. Los bloques del chunk reclamado se quedan.

### 2.5 Multijugador

- [ ] En `runServer`, dos jugadores pican a la vez con Vein Miner: cada uno rompe solo su veta.
- [ ] Un cliente sin el mod no puede entrar (el encantamiento se sincroniza). Es lo esperado.

## 3. Resultados

| Fecha | Versión | Entorno | Resultado | Notas |
| --- | --- | --- | --- | --- |
| 2026-09-30 | 1.0.0 | GameTest, NeoForge 21.1.252 | 16/16 (x5) | Automático, con comprobación de mutación |
| | | | | Pruebas manuales pendientes |
