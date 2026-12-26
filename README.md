# Nova Visuals (Fabric 1.21.4, Java 21)

## Сборка
Нужны JDK 21 и интернет. Gradle wrapper в архив не входит.

- IntelliJ IDEA: открыть папку как Gradle-проект, в настройках Gradle выбрать версию 8.12 и JDK 21,
  затем задачи `build` или `runClient`.
- Из консоли с установленным Gradle 8.12: `gradle wrapper --gradle-version 8.12`, затем `./gradlew build`.

Готовый мод: `build/libs/nova-1.0.0.jar`. Положить в `mods` вместе с Fabric API.

## Управление
- Right Shift: открыть/закрыть ClickGUI.
- ЛКМ по названию: вкл/выкл. ПКМ по строке или клик по `+`: настройки.
- Режимы: ЛКМ вперёд, ПКМ назад.
- HUD перетаскивается мышью при открытом меню. Tab или Edit HUD прячет панель.
- Конфиг: `.minecraft/config/nova.json` (сохраняется при закрытии меню и выходе).

## Структура
- `NovaClient` точка входа и мост Fabric -> EventBus
- `event/` шина и события
- `render/` RenderUtils (SDF-шейдер), WorldDraw, Animation
- `setting/`, `module/`, `config/`
- `gui/` ClickGUI и редактор HUD
- `hud/` Watermark, Keystrokes, ArmorHUD, PotionHUD, TargetHUD
- `module/visual/` прицел, кольца, шляпа, шлейф, Fullbright, NoRender
- `mixin/`

Новый модуль: наследник `Module`, добавить в список в `ModuleManager`.

## Замечания
- Сила размытия берётся из настройки игры «Размытие фона меню» (при 0 размытия нет).
- `HudRenderCallback` помечен deprecated, в 1.21.4 работает.
- Серверы могут запрещать Fullbright и подобные модули: проверяйте правила.
