#!/usr/bin/env bash
# Un móvil en pantalla sin móvil: emulador Android para probar un cambio de verdad sin
# depender del teléfono.
#
# Pantalla: 666x1480 a 240 dpi. NO es la del POCO X7 Pro en píxeles, pero SÍ en dp: 444.0x986.7
# frente a sus 443.6x986.2, y Compose mide en dp, así que el diseño es el mismo. A tamaño real
# (1220x2712) el render por software iba a 2 fps y llegaba a provocar ANR; bajando resolución y
# densidad en la misma proporción hay 1.0 Mpx que pintar en vez de 3.3. Ojo: `toca` usa píxeles
# REALES, o sea los de 666x1480.
#
# La ventana sale en el escritorio de Windows gracias a WSLg. La aceleración es KVM
# (virtualización anidada de WSL2), así que no hace falta tocar nada en Windows.
#
#   bash tools/emu.sh arranca          # abre el emulador (la 1a vez tarda ~1 min)
#   bash tools/emu.sh instala [apk]    # instala el bin/MiNutricion-*.apk más nuevo y abre la app
#   bash tools/emu.sh foto [nombre]    # captura -> bin/emu/<nombre>.png
#   bash tools/emu.sh toca X Y         # pulsa (coordenadas de la pantalla real, 666x1480)
#   bash tools/emu.sh desliza X1 Y1 X2 Y2 [ms]
#   bash tools/emu.sh escribe TEXTO
#   bash tools/emu.sh tecla back|home|enter|del
#   bash tools/emu.sh arbol            # jerarquía de vistas -> bin/emu/arbol.xml (para saber dónde tocar)
#   bash tools/emu.sh log              # logcat de la app (errores y trazas)
#   bash tools/emu.sh bd               # saca la base de datos -> bin/emu/nutricion.db
#   bash tools/emu.sh ventana          # por que no se ve la ventana (suele ser WSLg, no el emulador)
#   bash tools/emu.sh para
set -e

SDK="$HOME/.buildozer/android/platform/android-sdk"
SRC="/mnt/c/Users/Ivan Sola/Desktop/MiNutricionAndroid"
ADB="$SDK/platform-tools/adb"
APP="org.ivansola.minutricion"
OUT="$SRC/bin/emu"
export ANDROID_HOME="$SDK" ANDROID_SDK_ROOT="$SDK" ANDROID_AVD_HOME="$HOME/.android/avd"
# libpulse y su cadena, sacadas con apt-get download (sin root) porque el emulador las exige
export LD_LIBRARY_PATH="$HOME/emu-libs:$LD_LIBRARY_PATH"
mkdir -p "$OUT"

vivo() { pgrep -f "emulator -avd minutricion" > /dev/null; }

case "${1:-}" in
arranca)
  if vivo; then echo "ya estaba arrancado"; else
    cd "$SDK/emulator"
    setsid nohup ./emulator -avd minutricion -gpu swiftshader_indirect \
      -no-boot-anim -no-audio -no-snapshot-save > "$HOME/emu.log" 2>&1 < /dev/null &
    echo "arrancando..."
  fi
  "$ADB" wait-for-device
  # sys.boot_completed llega bastante después de que adb responda
  for _ in $(seq 1 90); do
    [ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ] && break
    sleep 4
  done
  echo "listo: $("$ADB" shell wm size | tr -d '\r')"
  ;;

instala)
  APK="${2:-$(ls -t "$SRC"/bin/MiNutricion-*.apk | head -1)}"
  echo "instalando $(basename "$APK")"
  "$ADB" install -r "$APK"
  "$ADB" shell am start -n "$APP/.MainActivity" > /dev/null
  sleep 6
  ;;

foto)
  F="$OUT/${2:-pantalla}.png"
  "$ADB" exec-out screencap -p > "$F"
  echo "$F"
  ;;

toca)     "$ADB" shell input tap "$2" "$3" ;;
desliza)  "$ADB" shell input swipe "$2" "$3" "$4" "$5" "${6:-300}" ;;
escribe)  "$ADB" shell input text "$(printf '%s' "$2" | sed 's/ /%s/g')" ;;
tecla)
  case "$2" in
    back) K=4 ;; home) K=3 ;; enter) K=66 ;; del) K=67 ;; *) K="$2" ;;
  esac
  "$ADB" shell input keyevent "$K"
  ;;

arbol)
  "$ADB" shell uiautomator dump /sdcard/arbol.xml > /dev/null
  "$ADB" pull /sdcard/arbol.xml "$OUT/arbol.xml" > /dev/null
  echo "$OUT/arbol.xml"
  ;;

log)
  "$ADB" logcat -d --pid="$("$ADB" shell pidof "$APP" | tr -d '\r')" 2>/dev/null | tail -"${2:-80}"
  ;;

bd)
  # la imagen google_apis (no la de Play Store) permite adb root: así se lee la BD de una
  # release, que no es debuggable y por tanto no vale run-as
  "$ADB" root > /dev/null; "$ADB" wait-for-device; sleep 2
  "$ADB" pull "/data/data/$APP/databases/nutricion.db" "$OUT/nutricion.db"
  ;;

ventana)
  # Si el emulador va (adb lo ve) pero no hay ventana, el culpable casi siempre es WSLg:
  # msrdc.exe es el puente que pinta las ventanas de Linux en el escritorio de Windows, y
  # cuando se cae, Weston sigue creandolas sin que lleguen a la pantalla. Se arregla con
  # "wsl --shutdown" desde Windows y volviendo a arrancar.
  if grep -qiE "exited with status 1.*msrdc" /mnt/wslg/stderr.log 2>/dev/null; then
    echo "AVISO: el puente RDP de WSLg (msrdc.exe) se ha caido."
    echo "       cierra WSL desde Windows con:  wsl --shutdown   y vuelve a 'arranca'"
  else
    echo "puente RDP de WSLg: OK"
  fi
  X="$HOME/emu-libs/deb/xu/usr/bin/xwininfo"
  [ -x "$X" ] && DISPLAY=:0 "$X" -root -children 2>/dev/null | sed -n '6,14p'
  ;;

para)
  "$ADB" emu kill 2>/dev/null || pkill -f "emulator -avd minutricion" || true
  echo "parado"
  ;;

*) sed -n '2,25p' "$0" ;;
esac
