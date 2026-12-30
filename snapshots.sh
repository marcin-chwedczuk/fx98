#!/bin/sh
# Renders the component browser's sample pages to images, to see what a change
# does to all of them:
#
#   ./snapshots.sh before                    # on the code before the change
#   ./snapshots.sh after                     # after it: lists the pages that differ
#   ./snapshots.sh after TableView,ListView  # only these pages
#
# The work is done by PageSnapshots.java; this only runs it through Maven.

case "$1" in
    before|after) ;;
    *) echo "Usage: $0 before|after [Page,Page...]" >&2; exit 2 ;;
esac

cd "$(dirname "$0")" || exit 1
out=component-browser/target/page-snapshots
mkdir -p "$out"
rm -f "$out/report.txt"

# -am builds the theme and the controls too, so they are never stale.
_JAVA_OPTIONS="-Djava.awt.headless=true -Dtestfx.robot=glass -Dtestfx.headless=true -Dprism.order=sw" \
./mvnw --batch-mode verify -pl component-browser -am \
    -Dskip.integration.tests=false -Dskip.unit.tests=true \
    -Dit.test=PageSnapshots -Dfailsafe.failIfNoSpecifiedTests=false \
    "-Dsnapshots.mode=$1" "-Dsnapshots.pages=$2" > "$out/maven.log" 2>&1
status=$?

[ -f "$out/report.txt" ] && cat "$out/report.txt"
if [ $status -ne 0 ]; then
    grep '^\[ERROR\]' "$out/maven.log" | head -15
    echo "Failed; see $out/maven.log" >&2
fi
exit $status
