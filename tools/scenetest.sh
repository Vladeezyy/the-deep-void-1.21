#!/bin/sh
# Runs port/DevScene (LOADER=neoforge|fabric) through the hang watchdog: Deep Void biomes and mobs, screenshots in
# <loader>/run/screenshots/scene_*.png. Extra arguments go to Gradle (-Pscene=lang). Log: build-scene-<loader>.log
{
cd "$(dirname "$0")/.."
. tools/watchdog.sh
LOADER=${LOADER:-neoforge}
case $LOADER in
	# the worktree's own dev process only: a run in another worktree of this repo has the same mod id
	neoforge) PROC="fml\.modFolders=the_deep_void%%$(printf '%s' "$PWD" | sed 's/[.+]/\\&/g')/" ;;
	fabric) PROC="fabric\.dli\.config=.*$(basename "$PWD" | sed 's/ /@@0020/g; s/[.+]/\\&/g')/" ;;
	*) echo "LOADER must be neoforge or fabric"; exit 2 ;;
esac
# a client stuck in world loading ignores SIGTERM (its shutdown hook waits for the server thread)
kill_dev() { pkill -f "$PROC" 2>/dev/null && sleep 5; pkill -9 -f "$PROC" 2>/dev/null; }
LOG=build-scene-$LOADER.log
rm -rf $LOADER/run/saves/dv_scene $LOADER/run/saves/dv_items $LOADER/run/saves/dv_brewing $LOADER/run/saves/dv_regress $LOADER/run/saves/dv_orb $LOADER/run/saves/dv_offhand $LOG
find $LOADER/run/screenshots -name 'scene_*.png' -delete 2>/dev/null
run_watched "$LOG" 900 ./gradlew :$LOADER:runScene --console=plain "$@"
code=$?
kill_dev
grep -E '\[scene\] ' $LOG | sed -E 's/^.*\[scene\] //' | grep -v '^tick' | head -40
echo "--- errors"
grep -E '/(ERROR|FATAL)\]|\[.*(ERROR|FATAL).*\]|Caused by|Exception' $LOG | sed -E 's/^\[[^]]*\] //' | cut -c1-250 | sort | uniq -c | sort -rn | head -25
[ $code -eq 0 ] && grep -q '\[scene\] CHECK FAIL' $LOG && code=1
exit $code
}
