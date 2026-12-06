from pathlib import Path
import argparse, shutil, sys
ROOT=Path(__file__).resolve().parents[1]
FILES=["index.html","mt.js","dashboard.js","planner.js","sleep.js","trade.js","habits.js","workouts.js","workout-store.js","backup.js","workout-ui.js","manifest.webmanifest","sw.js","icon.svg"]
SRC=ROOT/'web'; DST=ROOT/'app/src/main/assets'
p=argparse.ArgumentParser();p.add_argument('--check',action='store_true');a=p.parse_args();bad=[]
for n in FILES:
 s=SRC/n;d=DST/n
 if not s.is_file(): bad.append('missing web/'+n);continue
 if a.check:
  if not d.is_file() or s.read_bytes()!=d.read_bytes(): bad.append('stale Android mirror: '+n)
 else: d.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(s,d)
if bad: print('\n'.join(bad),file=sys.stderr);raise SystemExit(1)
print('PASS: '+str(len(FILES))+' web assets '+('match Android.' if a.check else 'copied to Android.'))
