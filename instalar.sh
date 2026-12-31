#!/usr/bin/env bash
# Instala las skills de "Skills para apps" donde Claude Code las encuentra.
#
# Claude Code solo carga skills desde <carpeta>/.claude/skills/<nombre>/SKILL.md,
# una carpeta por skill. Este repo las agrupa en subcarpetas, así que hay que
# "aplanarlas". El script lo hace y arregla los enlaces entre archivos.
#
# Uso:
#   ./instalar.sh                    instala en ~/.claude/skills (todos tus proyectos)
#   ./instalar.sh --proyecto RUTA    instala en RUTA/.claude/skills (solo ese proyecto)
#   ./instalar.sh --desinstalar      quita lo que instaló este script (con o sin --proyecto)
#   ./instalar.sh --forzar           pisa skills con el mismo nombre que no son de este repo
#
# Para actualizar: git pull y volver a correr el script.

set -euo pipefail

ORIGEN="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/Skills para apps"
BASE="$HOME/.claude"
DESINSTALAR=0
FORZAR=0

while [ $# -gt 0 ]; do
  case "$1" in
    --proyecto)
      [ $# -ge 2 ] || { echo "Falta la ruta después de --proyecto" >&2; exit 1; }
      [ -d "$2" ] || { echo "No existe la carpeta: $2" >&2; exit 1; }
      BASE="$(cd "$2" && pwd)/.claude"; shift 2 ;;
    --desinstalar) DESINSTALAR=1; shift ;;
    --forzar) FORZAR=1; shift ;;
    -h|--help) sed -n '2,16p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
    *) echo "Opción desconocida: $1 (probá con --help)" >&2; exit 1 ;;
  esac
done

DESTINO="$BASE/skills"
MANIFIESTO="$BASE/.goodapps-skills"

if [ ! -d "$ORIGEN" ]; then
  echo "No encuentro la carpeta 'Skills para apps' junto a este script." >&2
  exit 1
fi

if [ "$DESINSTALAR" -eq 1 ]; then
  if [ ! -f "$MANIFIESTO" ]; then
    echo "No hay nada instalado por este script en $BASE"
    exit 0
  fi
  while IFS= read -r nombre; do
    [ -n "$nombre" ] && rm -rf "${DESTINO:?}/$nombre"
  done < "$MANIFIESTO"
  rm -f "$BASE/MOBILE.md" "$BASE/MOTION-TOKENS.md" "$MANIFIESTO"
  echo "Listo: se quitaron las skills de GoodApps de $DESTINO"
  exit 0
fi

mkdir -p "$DESTINO"
instaladas=()
omitidas=()

while IFS= read -r -d '' archivo; do
  carpeta="$(dirname "$archivo")"
  nombre="$(basename "$carpeta")"
  destino_skill="$DESTINO/$nombre"

  # No pisar una skill ajena con el mismo nombre, salvo con --forzar.
  if [ -e "$destino_skill" ] && [ "$FORZAR" -eq 0 ]; then
    if ! { [ -f "$MANIFIESTO" ] && grep -qx "$nombre" "$MANIFIESTO"; }; then
      omitidas+=("$nombre")
      continue
    fi
  fi

  rm -rf "$destino_skill"
  cp -R "$carpeta" "$destino_skill"
  instaladas+=("$nombre")
done < <(find "$ORIGEN" -name SKILL.md -print0)

# Documentos compartidos: las skills los enlazan como ../../MOBILE.md,
# que apunta a la carpeta .claude/ una vez aplanadas.
cp "$ORIGEN/MOBILE.md" "$BASE/MOBILE.md"
cp "$ORIGEN/MOTION-TOKENS.md" "$BASE/MOTION-TOKENS.md"

# Dos ajustes por el cambio de lugar.
if [ -f "$DESTINO/onboarding/SKILL.md" ]; then
  # El nombre de la skill debe coincidir con su carpeta, y otras skills la llaman "onboarding".
  sed -i.bak -e 's/^name: app-onboarding-questionnaire$/name: onboarding/' \
             -e 's#(\.\./MOBILE\.md)#(../../MOBILE.md)#g' "$DESTINO/onboarding/SKILL.md"
  rm -f "$DESTINO/onboarding/SKILL.md.bak"
fi
if [ -f "$DESTINO/mobile-performance/SKILL.md" ]; then
  sed -i.bak 's#\.\./\.\./animaciones/improve-animations/#../improve-animations/#g' \
    "$DESTINO/mobile-performance/SKILL.md"
  rm -f "$DESTINO/mobile-performance/SKILL.md.bak"
fi

# Recordar qué instalamos para poder desinstalar sin tocar nada ajeno.
{
  [ -f "$MANIFIESTO" ] && cat "$MANIFIESTO"
  if [ ${#instaladas[@]} -gt 0 ]; then printf '%s\n' "${instaladas[@]}"; fi
} | sort -u > "$MANIFIESTO.tmp" || true
mv "$MANIFIESTO.tmp" "$MANIFIESTO"

echo "Instaladas ${#instaladas[@]} skills en $DESTINO"
if [ ${#omitidas[@]} -gt 0 ]; then
  echo "Omitidas (ya existía una skill con ese nombre; usá --forzar para pisarla): ${omitidas[*]}"
fi
echo "Abrí Claude Code y probá: «Usá la skill design-for-retention para mi idea de app»."
