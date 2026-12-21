"""Focused regression checks for Aged's desktop world-use and native browser input.

Attach to a disposable client prepared by prepare-production-fabric-audit.py.
The observer invokes real screen callbacks, the global keyboard callback, and
the real Character/Inventory maximize action. No user profile is modified.
"""
import argparse
import json
import re
import time
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('run', type=Path)
    parser.add_argument('--browser', choices=['emi', 'jei', 'rei'], required=True)
    parser.add_argument('--world-checks', action='store_true')
    args = parser.parse_args()
    run = args.run
    results = []
    sequence = 0
    if (run / 'reply.json').exists():
        sequence = json.loads((run / 'reply.json').read_text())['sequence']

    def send(kind, ticks=3, **values):
        nonlocal sequence
        sequence += 1
        command = dict(sequence=sequence, type=kind, ticks=ticks, **values)
        target = run / 'command.json'
        temporary = target.with_suffix('.pending')
        temporary.write_text(json.dumps(command), encoding='utf-8')
        temporary.replace(target)
        until = time.monotonic() + 45
        while time.monotonic() < until:
            reply = run / 'reply.json'
            if reply.exists():
                try:
                    data = json.loads(reply.read_text())
                    if data['sequence'] == sequence:
                        if 'error' in data:
                            raise RuntimeError(data['error'])
                        return data['client']
                except json.JSONDecodeError:
                    pass
            time.sleep(.1)
        raise TimeoutError(command)

    def check(name, condition, detail):
        row = dict(check=name, passed=bool(condition), detail=detail)
        results.append(row)
        (run / 'aged-input-results.json').write_text(json.dumps(results, indent=2), encoding='utf-8')
        print(json.dumps(row), flush=True)
        if not condition:
            raise AssertionError(name)

    def bread(state):
        return int(re.search(r'Count:(\d+)b', state['held']).group(1))

    def command(value, ticks=3):
        return send('command', command=value, ticks=ticks)

    send('close')
    command('gamemode survival UIAudit')
    if args.world_checks:
        command('difficulty normal')
        command('effect clear UIAudit')
        command('effect give UIAudit minecraft:hunger 2 255 true', 60)
        send('held', item='minecraft:bread', count=8)
        state = send('inventory')
        cell = next(w for w in state['workspaceWindows'] if w['kind'] == 'INVENTORY')['inventoryCells'][0]
        for name, release in [('world', dict(x=80, y=80)), ('window', dict(x=cell['x'], y=cell['y']))]:
            pressed = send('click', x=80, y=80, button=1, ticks=5)
            check('food use begins: ' + name, pressed['usingItem'] and bread(pressed) == 8, pressed['held'])
            released = send('release', **release, button=1, ticks=45, capture='food-release-' + name)
            check('short food use cancels: ' + name, not released['usingItem'] and bread(released) == 8, released['held'])
        pressed = send('click', x=80, y=80, button=1, ticks=40)
        released = send('release', x=80, y=80, button=1)
        check('full food hold still consumes', bread(released) < 8 and not released['usingItem'], released['held'])
        send('held', item='minecraft:bread', count=8)
        pressed = send('click', x=80, y=80, button=1, ticks=5)
        check('cleanup food use begins', pressed['usingItem'], pressed['held'])
        send('close', ticks=45)
        state = send('snapshot-server')
        check('closing desktop cancels use', not state['usingItem'] and bread(state) == 8, state['held'])
        command('tp UIAudit 8.5 65 12.5 180 75')
        command('fill 2 64 2 16 64 16 minecraft:stone')
        send('held', item='minecraft:wooden_pickaxe', count=1)
        send('inventory')
        state = send('click', x=100, y=350, button=0, ticks=8, capture='mining-feedback')
        check('continued mining avoids full break bursts', int(state['particles']) < 128,
              dict(particles=state['particles'], screenshot='mining-feedback'))
        send('release', x=100, y=350, button=0)
        send('close')
        command('effect clear UIAudit')
        command('effect give UIAudit minecraft:speed 60 0 true')
        command('effect give UIAudit minecraft:weakness 60 0 true')
        command('effect give UIAudit environmentz:comfort 60 0 true')
        send('inventory')
        state = send('character')
        window = next(w for w in state['workspaceWindows'] if w['kind'] == 'CHARACTER')
        if window['locked'] == 'true':
            lock = window['controls']['LOCK']
            send('click', **lock, button=0, ticks=1)
            state = send('release', **lock, button=0, ticks=1)
        character = next(w for w in state['workspaceWindows'] if w['kind'] == 'CHARACTER')['bounds']
        x, y = character['x'] + 30, character['y'] + 9
        send('click', x=x, y=y, button=0, ticks=1)
        send('drag', x=x, y=60, button=0, dx=0, dy=60-y, ticks=1)
        send('release', x=x, y=60, button=0, capture='effect-backgrounds')

    send('close')
    send('inventory')
    state = send('maximize-inventory', ticks=10, capture='native-' + args.browser)
    check('inventory maximizes', state['maximized'], state['screen'])
    state = send('native-search-focus', browser=args.browser, focused=True)
    check('native search owns focus', state['nativeTextFocus'], state['screen'])
    before = state['nativeSearchText']
    state = send('keyboard-event', key=69, action=1, ticks=35)
    check('holding E while searching preserves native view', state['maximized'], state['screen'])
    send('character-event', character=101)
    state = send('keyboard-event', key=69, action=0, capture='search-e-' + args.browser)
    check('E types into native search', state['maximized'] and state['nativeSearchText'] == before + 'e', state['nativeSearchText'])
    send('native-search-focus', browser=args.browser, focused=False)
    send('keyboard-event', key=69, action=1, ticks=1)
    state = send('keyboard-event', key=69, action=0)
    check('unfocused E returns to desktop', not state['maximized'] and state['screen'].endswith('InventoryDesktopScreen'), state['screen'])
    send('close')
    (run / 'aged-input-results.json').write_text(json.dumps(results, indent=2), encoding='utf-8')


if __name__ == '__main__':
    main()
