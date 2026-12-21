"""Focused detached recipe-book ownership regression in a disposable Aged client."""
import argparse
import json
import runpy
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
Q = runpy.run_path(str(ROOT / 'tools/run-aged-character-qa.py'))['CharacterChecks']


def run(folder, reproduce):
    folder = folder.resolve()
    assert folder.is_relative_to(ROOT/'build/remaining-ui-audit/gameplay')
    q = Q(folder)
    q.send('gui-scale', scale=2, width=1280, height=900)
    q.send('command', command='gamemode survival UIAudit')
    q.send('command', command='clear UIAudit')
    q.send('visual-mode', enabled=True)

    def setup(block):
        q.send('close')
        # LevelZ gates workstation use for the fresh level-zero test player.
        q.send('command', command='gamemode creative UIAudit')
        q.send('command', command='setblock 8 65 10 minecraft:'+block)
        q.send('open-at', x=8, y=65, z=10, ticks=8)
        q.send('command', command='gamemode survival UIAudit')
        return q.send('inventory')

    def book(state):
        w = next(w for w in state['workspaceWindows'] if w['kind']=='CONTAINER')
        # Actual built-in control coordinates, including the button center.
        dx, dy = (142, 48) if w['name'].endswith('/Crafting') else (46, 71)
        return {**w, 'recipeBookTarget': dict(x=w['bounds']['x']+dx, y=w['bounds']['y']+dy)}

    def item_update(label, item, count, broken=False):
        state = q.send('command', command=f'item replace entity UIAudit inventory.0 with minecraft:{item} {count}', ticks=12)
        local = next(x['item'] for x in state['physicalInventory'] if x['index']==9)
        server = q.snapshot()
        actual = q.physical(server,9)
        equal = local==actual
        q.check(label, not equal if broken else equal, dict(client=local,server=actual))
        return state

    state = setup('crafting_table')
    q.check('setup starts with the player inventory as active owner', state['activeMenu']['inventory'],state['activeMenu'])
    target = book(state)['recipeBookTarget']
    state = q.click(target['x'],target['y'])
    if reproduce:
        q.check('baseline reproduces recipe-book initialization stealing the active menu', not state['activeMenu']['inventory'],state['activeMenu'])
        q.send('maximize-window',instance=book(state)['instance'])
        q.send('keyboard-event',key=69,action=1,ticks=45)
        q.send('keyboard-event',key=69,action=0,ticks=4)
        state=q.send('inventory')
        q.check('baseline stale crafting menu survives closing its window', not state['activeMenu']['inventory'],state['activeMenu'])
        item_update('baseline skips a subsequent server inventory update','diamond',7,broken=True)
    else:
        q.check('crafting book initialization preserves the player menu', state['activeMenu']['inventory'],state['activeMenu'])
        item_update('crafting book does not suppress server slot updates','diamond',7)
        # Moving an initialized book forces another native init with new synthetic coordinates.
        state=q.send('wait');w=book(state)
        if w['locked']=='true':state=q.click(**w['controls']['LOCK']);w=book(state)
        x=w['bounds']['x']+30;y=w['bounds']['y']+8
        q.send('click',x=x,y=y,button=0,ticks=1)
        q.send('drag',x=90,y=60,button=0,dx=90-x,dy=60-y,ticks=1)
        state=q.send('release',x=90,y=60,button=0,ticks=3)
        target=book(state)['recipeBookTarget'];state=q.click(target['x'],target['y'])
        q.check('repositioning and reinitializing the book preserves menu ownership',state['activeMenu']['inventory'],state['activeMenu'])
        item_update('reinitialized book still receives server slot updates','oak_planks',4)
        for block in ('furnace','smoker','blast_furnace'):
            state=setup(block);target=book(state)['recipeBookTarget'];state=q.click(target['x'],target['y'])
            q.check(block+' book preserves menu ownership',state['activeMenu']['inventory'],state['activeMenu'])
            item_update(block+' book receives server slot updates','diamond',7)
        state=setup('crafting_table');target=book(state)['recipeBookTarget'];state=q.click(target['x'],target['y'])
        w=book(state);state=q.send('maximize-window',instance=w['instance'])
        q.check('crafting still maximizes after using its book',state['maximized'],state['screen'])
        q.send('native-pointer',offsetX=16,offsetY=92,ticks=3)
        q.send('keyboard-event',key=82,action=1,ticks=1)
        state=q.send('keyboard-event',key=82,action=0,ticks=5)
        q.check('native EMI recipe navigation still opens',state['screen']=='dev.emi.emi.screen.RecipeScreen',state['screen'])
        q.send('screen-close')
        q.send('keyboard-event',key=69,action=1,ticks=45)
        state=q.send('keyboard-event',key=69,action=0,ticks=4)
        q.check('hold Inventory closes the maximized workspace and restores player menu',state['screen']=='none' and state['activeMenu']['inventory'],state['activeMenu'])
        q.send('inventory');item_update('inventory updates still work after maximize/EMI/close-all','gold_ingot',5)
    launch=json.loads((folder/'launch.json').read_text());diagnostics=Path(launch['cwd'])/'siu-diagnostics'
    (diagnostics/'capture.request').write_text('')
    deadline=time.monotonic()+20
    while time.monotonic()<deadline:
        status=json.loads((diagnostics/'status.json').read_text())
        if status['state']=='complete':break
        time.sleep(.1)
    else:raise TimeoutError('diagnostic evidence capture')
    result=dict(scope='Focused recipe-book menu ownership, server slot updates, native maximize/EMI cleanup; disposable Aged 1.20.1 Fabric',reproduce=reproduce,checks=q.results,capture=status['capture'])
    (ROOT/'output/aged-recipe-book-fix'/('baseline-results.json' if reproduce else 'fixed-results.json')).write_text(json.dumps(result,indent=2))
    q.sequence+=1;(folder/'command.json').write_text(json.dumps(dict(sequence=q.sequence,type='finish',ticks=1)))
    print('PASS',len(q.results),'focused assertions',flush=True)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('run',type=Path);p.add_argument('--reproduce',action='store_true');a=p.parse_args();run(a.run,a.reproduce)
