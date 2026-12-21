"""Focused maximized Inventory -> LibZ tab -> return regression checks for Aged."""
import json,runpy
from pathlib import Path
Q=runpy.run_path(str(Path(__file__).with_name('run-aged-character-qa.py')))['CharacterChecks']

def tap(q,key=69):
    q.send('keyboard-event',key=key,action=1,ticks=1)
    return q.send('keyboard-event',key=key,action=0,ticks=5)

def native_tab(q,index,**values):
    q.send('native-tab-pointer',index=index,ticks=4)
    return q.send('native-inventory-tab',index=index,ticks=12,**values)

def native_click(q,x,y,**values):
    state=q.send('native-pointer',offsetX=x,offsetY=y,ticks=4);b=state['nativeBounds']
    return q.click(b['x']+x,b['y']+y,**values)

def windows(state):
    return {w['instance']:(w['kind'],w['bounds']) for w in state['workspaceWindows'] if w['persistentHidden']=='false'}

def setup(q):
    q.send('close');q.send('inventory');return q.send('character')

def restored(q,state,baseline,label):
    q.check(label+' restores desktop once',state['screen'].endswith('InventoryDesktopScreen') and not state['maximized'] and not state['nativeViewSaved'],{k:state[k] for k in ['screen','maximized','nativeViewSaved']})
    q.check(label+' preserves windows and placement',windows(state)==baseline,windows(state))
    q.check(label+' restores the player menu',state['activeMenu']['inventory'],state['activeMenu'])

def fixed_checks(q):
    for index,name in [(1,'Skills'),(2,'Jobs'),(3,'Party')]:
        for route in ['E','Escape','native close']:
            state=setup(q);baseline=windows(state);q.send('maximize-inventory');state=native_tab(q,index)
            q.check(name+' inherits maximized return ('+route+')',state['maximized'] and state['nativeViewSaved'],state['screen'])
            state=q.send('screen-close') if route=='native close' else tap(q,69 if route=='E' else 256)
            restored(q,state,baseline,name+' / '+route)
            # Dismiss the restored desktop, then reopen with exactly one E gesture.
            state=tap(q,256);q.check('desktop dismisses after '+name+' / '+route,state['screen']=='none',state['screen'])
            state=tap(q);q.check('one E reopens Inventory after '+name+' / '+route,any(w['kind']=='INVENTORY' and w['persistentHidden']=='false' for w in state['workspaceWindows']),state['screen'])

    state=setup(q);baseline=windows(state);q.send('maximize-inventory');native_tab(q,1)
    state=native_click(q,23,98);q.check('nested skill detail keeps return lifetime',state['maximized'] and state['screen'].endswith('SkillInfoScreen'),state['screen'])
    state=tap(q,75);q.check('native detail Back remains maximized Skills',state['maximized'] and state['screen'].endswith('SkillScreen'),state['screen'])
    state=native_tab(q,0);q.check('bag tab creates a tracked native Inventory',state['maximized'] and state['screen'].endswith('class_490'),state['screen'])
    restored(q,tap(q),baseline,'bag tab / E')

    # Preserve both carried items and crafting inputs across native screen lifecycles.
    state=setup(q);q.send('command',command='clear UIAudit');q.send('command',command='item replace entity UIAudit inventory.0 with minecraft:diamond 5');state=q.send('wait')
    state=q.click(*q.inventory_point(state,9));q.check('carried-stack setup', 'minecraft:diamond' in state['carried'],state['carried'])
    q.send('maximize-inventory');native_tab(q,1);native_tab(q,2);native_tab(q,3);state=native_tab(q,0)
    q.check('carried stack survives full native tab chain','minecraft:diamond' in state['activeMenu']['carried'] and 'Count:5b' in state['activeMenu']['carried'],state['activeMenu'])
    state=tap(q);state=q.click(*q.inventory_point(state,9));snapshot=q.snapshot()
    q.check('carried stack returns intact on server','Count:5b' in q.physical(snapshot,9) and 'minecraft:diamond' in q.physical(snapshot,9),q.physical(snapshot,9))
    q.send('command',command='item replace entity UIAudit inventory.0 with minecraft:oak_planks 2');state=q.send('wait');q.click(*q.inventory_point(state,9));q.send('maximize-inventory')
    state=q.send('slot',slot=1,button=0,ticks=8);q.check('native crafting input setup','minecraft:oak_planks' in state['playerCrafting'][1],state['playerCrafting'])
    native_tab(q,1);native_tab(q,2);native_tab(q,0);state=tap(q)
    q.send('player-menu-probe');craft=json.loads((q.run/'player-menu-state.json').read_text())['crafting']
    q.check('native tab return preserves crafting input on server','minecraft:oak_planks' in craft[1] and 'Count:2b' in craft[1],craft)

    state=setup(q);baseline=windows(state);q.send('maximize-inventory');state=native_tab(q,3)
    field=next(w for w in state['nativeWidgets'] if 'text' in w)
    q.click(field['x']+8,field['y']+7);q.send('text',text='Alex')
    state=q.send('keyboard-event',key=69,action=1,ticks=35)
    q.check('Party search blocks inventory hold shortcut',state['maximized'] and state['screen'].endswith('PartyScreen'),state['screen'])
    q.send('character-event',character=101);state=q.send('keyboard-event',key=69,action=0)
    q.check('E types in native Party search',next(w['text'] for w in state['nativeWidgets'] if 'text' in w)=='Alexe',state['nativeWidgets'])
    restored(q,tap(q,256),baseline,'Party search / Escape')

    state=setup(q);baseline=windows(state);q.send('maximize-inventory');q.send('native-search-focus',browser='emi',focused=True)
    state=q.send('keyboard-event',key=69,action=1,ticks=35);q.check('native EMI search still blocks inventory hold',state['maximized'],state['screen'])
    q.send('keyboard-event',key=69,action=0);q.send('native-search-focus',browser='emi',focused=False)
    restored(q,tap(q),baseline,'unfocused native EMI / E')

    state=setup(q);baseline=windows(state);q.send('maximize-inventory');state=native_click(q,166,9)
    q.check('native Nutrition inherits return lifetime',state['maximized'] and state['screen'].endswith('NutritionScreen'),state['screen'])
    state=native_click(q,10,10);q.check('Nutrition back creates tracked native Inventory',state['maximized'] and state['screen'].endswith('class_490'),state['screen'])
    restored(q,tap(q),baseline,'Nutrition back / E')

    state=setup(q);q.send('maximize-inventory');native_tab(q,1)
    state=q.send('keyboard-event',key=69,action=1,ticks=40)
    q.check('holding E on native Skills closes all windows',state['screen']=='none' and not state['nativeViewSaved'] and not state['workspaceWindows'],state['screen'])
    state=q.send('keyboard-event',key=69,action=0);q.check('hold release does not reopen a window',state['screen']=='none',state['screen'])
    state=tap(q);q.check('one E reopens after native close-all',any(w['kind']=='INVENTORY' for w in state['workspaceWindows']))

    state=setup(q);baseline=windows(state);q.send('maximize-inventory');state=native_tab(q,2)
    b=state['nativeBounds'];q.send('native-pointer',offsetX=state['guiWidth']//2-b['x'],offsetY=1-b['y'],ticks=12)
    q.send('mouse-button-event',button=0,action=1,ticks=1);state=q.send('mouse-button-event',button=0,action=0,ticks=5)
    restored(q,state,baseline,'top Return button from Jobs')
    q.send('close')

def ordinary_checks(q):
    q.send('plain-native-inventory');state=native_tab(q,1)
    q.check('ordinary native tabs do not acquire SIU return state',state['screen'].endswith('SkillScreen') and not state['maximized'] and not state['nativeViewSaved'],state['screen'])
    state=tap(q,256);q.check('ordinary native tab closes to gameplay',state['screen']=='none' and not state['nativeViewSaved'],state['screen'])
    state=tap(q);q.check('one E opens SIU after ordinary native tab',any(w['kind']=='INVENTORY' for w in state['workspaceWindows']))
    q.send('close')
    state=setup(q);q.tab(1,'SkillScreen');state=q.send('wait')
    q.check('embedded Skills remains a desktop page without native return state',state['screen'].endswith('InventoryDesktopScreen') and not state['nativeViewSaved'])
    state=q.tab(0,'inventory');q.check('embedded Inventory tab still restores Character',q.char(state)['bounds']['height']==102)
    q.send('close')

def baseline_checks(q):
    for route in ['E','Escape','native close']:
        state=setup(q);baseline=windows(state);state=q.send('maximize-inventory')
        q.check('vanilla native Inventory active / '+route,state['maximized'])
        state=q.send('screen-close') if route=='native close' else tap(q,69 if route=='E' else 256)
        restored(q,state,baseline,'vanilla / '+route)
    q.send('close')

def run(folder,before=False):
    q=Q(folder)
    if 'baseline' in folder.name or 'controls' in folder.name:
        q.send('command',command='gamemode survival UIAudit');q.send('close')
        if 'baseline' in folder.name:baseline_checks(q)
        else:ordinary_checks(q)
        (folder/'native-return-results.json').write_text(json.dumps(q.results,indent=2));print('PASSED',len(q.results),'focused checks',flush=True);return
    q.send('command',command='gamemode survival UIAudit');q.send('close');q.send('inventory');q.send('character')
    state=q.send('maximize-inventory')
    q.check('Inventory maximizes',state['maximized'],state['screen'])
    state=native_tab(q,1,capture='native-skills')
    q.check('native Skills tab opens',state['screen'].endswith('SkillScreen'),state['screen'])
    if before:
        print('AFTER TAB',json.dumps({k:state[k] for k in ['screen','maximized','nativeViewSaved']}),flush=True)
        state=q.send('screen-close');print('AFTER CLOSE',json.dumps({k:state[k] for k in ['screen','maximized','nativeViewSaved']}),flush=True)
        state=tap(q);inventory=any(w['kind']=='INVENTORY' for w in state['workspaceWindows'])
        print('AFTER FIRST E',state['screen'],'Inventory present:',inventory,flush=True)
        q.check('reported first-E failure reproduced',not inventory,state['screen'])
        state=tap(q);q.check('second E reopens Inventory',any(w['kind']=='INVENTORY' for w in state['workspaceWindows']),state['screen'])
    else:
        q.send('screen-close');fixed_checks(q)
    (folder/'native-return-results.json').write_text(json.dumps(q.results,indent=2))
    print('PASSED',len(q.results),'focused checks',flush=True)

if __name__=='__main__':
    import argparse
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run',type=Path);parser.add_argument('--reproduce',action='store_true')
    args=parser.parse_args();run(args.run,args.reproduce)
