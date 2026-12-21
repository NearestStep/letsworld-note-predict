## 1.3.19

- Скрытие эффектов с `showIcon() == false` в списке эффектов инвентаря (`EffectsInInventory`).
- Нужно для визуального WITHER «Распада II» (чёрные сердца в HUD остаются, иконка в инвентаре не показывается).

## 1.3.18

- Слияние двух 1.3.17: тултипы no-wrap + закалённое стекло (тени/AO/свет).
- Стекло (basedrum/9): `isSolidRender=false`, `lightDampening=0`, sky, shade 1, empty occlusion, connect faces; remap AO off; частицы как glass (из 1.3.16/1.3.17).
- Тултипы: `Tooltip.splitTooltip` без width-wrap (170px → MAX) для центрированного лора BetterGUI.

## 1.3.17

- Тултипы: `Tooltip.splitTooltip` без width-wrap (было 170px в MC 26.4 при `split_lines`).
- (параллельно) Закалённое стекло: убрано AO-пятно на траве (Sodium LightDataAccess); remap `useAmbientOcclusion=false`; частицы разрушения как glass.

## 1.3.11

- Предикт постановки `seismic_tnt` (note_block variation 7).
- Подожжённый `TNTPrimed` с тегом/именем/состоянием `seismic_tnt` рисуется оранжевой текстурой пака (ванильное мигание и раздув).

# Changelog — letsworld-note-predict

## 1.3.0 — 2026-11-21
- STA-81: client render for spore torch + lantern (ADD_TYPED / REMOVE_TYPED on letsworld:spore_campfire).
- Remap vanilla torch/lantern sprites when position marked by server (or client predict on place).
- Base: 1.2.1 campfire purple mesh + note-block predict.

## 1.2.1 — 2026-11-17
- Purple spore campfire mesh (channel letsworld:spore_campfire).

## 1.1.0 — 2026-11-12
- carbide/graphite/silicon block predict.

## 1.0.0 — 2026-08-17
- NoteBlockMixin + mixer/aragonite predict.