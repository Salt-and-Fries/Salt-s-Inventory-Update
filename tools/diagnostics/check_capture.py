"""Focused helper smoke test. Only runs against an explicitly prepared disposable QA client."""
import argparse
import json
import runpy
import struct
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--run', type=Path, required=True)
    parser.add_argument('--history', action='store_true', help='Also verify the 0.2.0 rolling history/input/packet hooks')
    args = parser.parse_args()
    run = args.run.resolve()
    assert run.is_relative_to(ROOT / 'build/remaining-ui-audit/gameplay'), 'Disposable audit directory required'
    launch = json.loads((run / 'launch.json').read_text())
    runtime = Path(launch['cwd'])
    assert runtime.is_relative_to(ROOT / 'build/remaining-ui-audit/production-runtime')
    Q = runpy.run_path(str(ROOT / 'tools/run-aged-character-qa.py'))['CharacterChecks']
    q = Q(run)
    diagnostics = runtime / 'siu-diagnostics'
    results = []

    def check(label, passed):
        results.append(dict(check=label, passed=bool(passed)))
        print(label, bool(passed), flush=True)
        assert passed, label

    def request(label):
        before = set((diagnostics / 'captures').iterdir())
        (diagnostics / 'capture.request').write_text('arbitrary text is ignored, never evaluated')
        deadline = time.monotonic() + 40
        while time.monotonic() < deadline:
            fresh = set((diagnostics / 'captures').iterdir()) - before
            if fresh and (next(iter(fresh)) / 'completion.json').exists():
                folder = next(iter(fresh))
                check(label + ': completed', json.loads((folder / 'completion.json').read_text())['status'] == 'complete')
                return folder
            time.sleep(.1)
        raise TimeoutError(label)

    check('Idle helper creates no captures', not list((diagnostics / 'captures').iterdir()))
    q.send('command', command='gamemode survival UIAudit')
    q.send('command', command='clear UIAudit')
    q.send('command', command='item replace entity UIAudit inventory.0 with minecraft:diamond 7')
    q.send('command', command='setblock 8 65 10 minecraft:chest')
    q.send('open-at', x=8, y=65, z=10, ticks=10)
    q.send('inventory')
    before = q.send('character')
    folder = request('Desktop capture')
    after = q.send('wait')
    first = json.loads((folder / 'sample-1-client.json').read_text())
    second = json.loads((folder / 'sample-2-client.json').read_text())
    for number in (1, 2):
        c = json.loads((folder / f'sample-{number}-client.json').read_text())
        s = json.loads((folder / f'sample-{number}-server.json').read_text())
        check(f'Sample {number}: client diamond count', c['player']['inventory'][9]['item']['id'] == 'minecraft:diamond' and c['player']['inventory'][9]['item']['count'] == 7)
        check(f'Sample {number}: integrated server agrees', s['player']['inventory'][9]['item'] == c['player']['inventory'][9]['item'])
        check(f'Sample {number}: captures detached SIU chest', any('class_1707' in m['identity'] for m in s['siuDetachedMenus']))
        check(f'Sample {number}: captures SIU windows', len(c['siu']['desktopFields']['windows']) >= 3)
        check(f'Sample {number}: captures sync state', 'SESSION_STATE_IDS' in c['siu']['sync'])
        check(f'Sample {number}: reads Smooth Swapping', isinstance(c['smoothSwapping'], dict) and 'oldStacks' in c['smoothSwapping'])
        png = (folder / f'sample-{number}-screen.png').read_bytes()
        check(f'Sample {number}: valid framebuffer PNG', png[:8] == b'\x89PNG\r\n\x1a\n' and min(struct.unpack('>II', png[16:24])) >= 400)
        check(f'Sample {number}: no capture error files', not list(folder.glob('*error*')))
    check('Capture preserves screen identity', first['screen'] == second['screen'])
    check('Capture preserves active menu identity', first['player']['activeMenu']['identity'] == second['player']['activeMenu']['identity'])
    check('Capture preserves window list and geometry', before['workspaceWindows'] == after['workspaceWindows'])
    check('Capture preserves physical inventory and carried stack', first['player'] == second['player'])
    versions = json.loads((folder / 'environment.json').read_text())['mods']
    check('Records actual helper, SIU and animation mod versions', {'siu_diagnostics', 'salts_inventory_update', 'smoothswapping'}.issubset({m['id'] for m in versions}))
    check('Consumes trigger once', not (diagnostics / 'capture.request').exists())
    check('Log tail bounded', (folder / 'latest-log-tail.txt').stat().st_size <= 131072)
    # A maximized native screen must be captured without returning to the desktop.
    time.sleep(3)
    q.send('maximize-inventory')
    if args.history:
        q.send('native-pointer', offsetX=80, offsetY=76)
        q.send('mouse-button-event', button=0, action=1, ticks=1)
        q.send('mouse-button-event', button=0, action=0, ticks=2)
        q.send('keyboard-event', key=340, action=1, ticks=1)
        q.send('keyboard-event', key=340, action=0, ticks=1)
    native = request('Maximized capture')
    c = json.loads((native / 'sample-1-client.json').read_text())
    d = json.loads((native / 'sample-2-client.json').read_text())
    check('Native view is captured and kept open', 'screenMenu' in c and c['screen'] == d['screen'] and 'InventoryDesktopScreen' not in c['screen'])
    check('Native return state retained', isinstance(c['siu']['nativeView']['active'], dict))
    if args.history:
        history = [json.loads(line) for line in (native / 'history.jsonl').read_text().splitlines()]
        kinds = {e['type'] for e in history}
        info = json.loads((native / 'history-info.json').read_text())
        check('History retains events before the capture request', history[0]['time'] < c['time'])
        check('History sequence is ordered and unique', [e['sequence'] for e in history] == sorted({e['sequence'] for e in history}))
        check('Client and integrated server inventory history recorded', {'client.inventory.baseline','client.inventory.delta','server.inventory.baseline'}.issubset(kinds))
        check('Mouse press/release hooks observe normal input', {'mouse.press.before','mouse.press.after','mouse.release'}.issubset(kinds))
        check('Modifier press/release hooks observe normal input', {'control.press','control.release'}.issubset(kinds))
        check('Vanilla slot/content packet hooks are active', info['packetHooksSeen'].get('slot',0)>0 and info['packetHooksSeen'].get('content',0)>0)
        check('History observer has no errors', not info['observerErrorSeen'])
        # Enter EMI through its real native recipe hotkey over the known diamond stack.
        q.send('native-pointer', offsetX=16, offsetY=92, ticks=3)
        q.send('keyboard-event', key=82, action=1, ticks=1)
        emi = q.send('keyboard-event', key=82, action=0, ticks=5)
        check('Native EMI navigation setup opens real recipe screen', emi['screen']=='dev.emi.emi.screen.RecipeScreen')
        q.send('screen-close', ticks=5)
        # A third capture includes the complete entry/return navigation.
        time.sleep(3)
        route = request('EMI route capture')
        route_history = [json.loads(line) for line in (route/'history.jsonl').read_text().splitlines()]
        check('History records EMI screen entry', any(e['data'].get('screen','').startswith('dev.emi.emi.screen.RecipeScreen') for e in route_history if isinstance(e['data'].get('screen'),str)))
        check('History records maximized view ownership', any(e['data'].get('nativeView') for e in route_history))
        check('History includes SIU window names and instances', any(any(w.get('title')=='Inventory' and w.get('apiInstanceId') for w in e['data'].get('windows',[])) for e in route_history))
    time.sleep(1)
    check('No repeated capture while idle', len(list((diagnostics / 'captures').iterdir())) == (3 if args.history else 2))
    summary = dict(scope='Focused on-demand diagnostics checks in disposable Aged 1.20.1 Fabric; no full functional suite',
        checks=results, captures=[str(folder), str(native)] + ([str(route)] if args.history else []))
    (ROOT / 'output/diagnostics' / ('history-check-results.json' if args.history else 'check-results.json')).write_text(json.dumps(summary, indent=2))
    q.sequence += 1
    (run / 'command.json').write_text(json.dumps(dict(sequence=q.sequence, type='finish', ticks=1)))


if __name__ == '__main__':
    main()
