# Pruebas de BetterMining

## 1. Pruebas automáticas (GameTest)

```sh
./gradlew runGameTestServer
```

Tiene que terminar con `All 20 required tests passed :)`. Un jugador simulado en supervivencia pica con
`ServerPlayerGameMode#destroyBlock`, la misma llamada en la que acaba un clic real. Así se ejecutan de verdad
BreakEvent, el desgaste de la herramienta, las tablas de botín, Fortune/Silk Touch y el modificador de Smelting Touch.

| Test | Qué comprueba |
| --- | --- |
| `enchantmentDefinitions` | Niveles, Smelting Touch incompatible con Silk Touch y compatible con Fortune, tags de obtención, que no sea tesoro, que no esté en el equipo de mobs, y los items admitidos. |
| `veinMinerDefaultsAre3_6_12ExtraBlocks` | Los valores por defecto son 3 / 6 / 12 bloques extra y agacharse es obligatorio. |
| `veinMinerLevel1/2/3OnCopperVeinOf14Breaks1Plus3/6/12` | Veta de 14 menas de cobre, pico de hierro, agachado: rompe exactamente 1 + 3, 1 + 6 y 1 + 12 (la picada más las extra). Cada bloque gasta 1 de durabilidad. |
| `veinMinerWithoutSneakingBreaksOnlyTheMinedBlock` | En los tres niveles, sin agacharse solo se rompe la mena picada. |
| `veinMinerVeinSmallerThanLimitBreaksWholeVein` | Una veta de 5 con el nivel III (12 extra) se rompe entera. |
| `veinMinerDiagonalOnlyVein` | Veta de 6 unida solo por esquinas: el nivel I rompe las 3 más cercanas y el nivel III la veta entera. |
| `veinMinerLeavesSeparatedVeinIntact` | Dos vetas separadas por un bloque de aire: solo se rompe la picada. |
| `veinMinerNeedsSneaking` | Sin agacharse, solo rompe el bloque picado. |
| `veinMinerNeedsCorrectTool` | Un pico de madera en hierro no activa la veta ni suelta nada. |
| `veinMinerFollowsDiagonalsOfSameBlockOnly` | Sigue las diagonales, no rompe otra mena distinta pegada ni menas sin conexión. |
| `veinMinerWithFortune` | Fortune III sobre 13 menas de carbón (1 + 12) da más de 13 carbones. |
| `veinMinerWithSilkTouch` | Silk Touch: 8 bloques de mena, ningún hierro en bruto. |
| `veinMinerStopsBeforeToolBreaks` | Un pico con 4 usos rompe 3 bloques y se queda con 1 uso, sin romperse. |
| `veinMinerRespectsCancelledBreakEvents` | Si otro mod cancela el BreakEvent de un bloque, ese bloque se queda y el resto se rompe. |
| `smeltingTouchIron/Gold/Copper` | Hierro → 1 lingote, oro de pizarra profunda → 1 lingote, cobre → 2-5 lingotes, sin material en bruto. |
| `smeltingTouchLeavesUnsmeltableDrops` | La mena de diamante sigue soltando 1 diamante (no hay receta de horno). |
| `smeltingTouchWithVeinMinerAndFortune` | 13 menas de hierro (1 + 12) con Fortune III: todo fundido y más de 13 lingotes. |

## 2. Pruebas manuales

Preparación: `./gradlew runClient`, un mundo en creativo con trucos, y cambia a `/gamemode survival` para picar.

```
/give @s minecraft:diamond_pickaxe[enchantments={levels:{"bettermining_sf:vein_miner":3}}]
/give @s minecraft:diamond_pickaxe[enchantments={levels:{"bettermining_sf:smelting_touch":1,"minecraft:fortune":3}}]
/give @s minecraft:enchanted_book[stored_enchantments={levels:{"bettermining_sf:vein_miner":1}}]
```

### 2.1 Vein Miner

- [ ] Agachado, pica una veta de 14 menas de cobre (p. ej. hecha con `/fill`) con un pico de hierro. Nivel I: se rompen 4
      (la picada + 3). Nivel II: 7 (1 + 6). Nivel III: 13 (1 + 12).
- [ ] En una veta más pequeña que el límite, se rompe entera.
- [ ] Sin agacharte, solo se rompe un bloque.
- [ ] Con `require_sneaking = false` en la config, se activa sin agacharte.
- [ ] Cambia los límites en la config (p. ej. `extra_blocks_level_1 = 5`), recarga el mundo y compruébalo: la picada + 5.
- [ ] Si tienes un `bettermining_sf-common.toml` antiguo con `max_blocks_level_*`, al arrancar se sustituye por
      `extra_blocks_level_*` con 3 / 6 / 12.
- [ ] `blocked_blocks = ["minecraft:diamond_ore"]`: el diamante ya no se pica en veta.
- [ ] `allowed_blocks = ["#minecraft:logs"]` con un pico: los troncos siguen sin romperse en veta, porque el pico
      no es la herramienta correcta. Es lo esperado.
- [ ] Con un pico casi roto, se detiene y el pico no se rompe.
- [ ] Los drops y la experiencia de cada bloque aparecen en su posición.
- [ ] El sonido y las partículas de romper bloque se ven bien (esto no lo cubren los tests).
- [ ] Rendimiento: el nivel III (13 bloques) no produce tirones, ni con límites altos en la config (p. ej. 64).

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
| 2026-09-30 | 1.0.0 | GameTest, NeoForge 21.1.252 | 20/20 (x5) | Límites como bloques extra (3 / 6 / 10), con comprobación de mutación |
| 2026-09-30 | 1.0.0 | GameTest, NeoForge 21.1.252 | 20/20 (x3) | Nivel III a 12 bloques extra (3 / 6 / 12) |
| | | | | Pruebas manuales pendientes |
