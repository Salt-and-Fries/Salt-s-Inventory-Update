"""Focused 1.20.1 LibZ/BackSlot checks against a disposable production client.

Requires Aged plus Accessories, Core and Compatibility; see the production audit
preparer. Uses real screen callbacks and the mods' normal server packets.
"""
import argparse,json,time
from pathlib import Path

class CharacterChecks:
    def __init__(self,run):
        self.run=run;self.results=[]
        self.sequence=json.loads((run/'reply.json').read_text())['sequence'] if (run/'reply.json').exists() else 0
    def send(self,kind,ticks=3,**values):
        self.sequence+=1;target=self.run/'command.json';temporary=target.with_suffix('.pending')
        temporary.write_text(json.dumps(dict(sequence=self.sequence,type=kind,ticks=ticks,**values)))
        deadline=time.monotonic()+5
        while True:
            try:temporary.replace(target);break
            except PermissionError:
                if time.monotonic()>=deadline:raise
                time.sleep(.02)
        until=time.monotonic()+45
        while time.monotonic()<until:
            try:
                data=json.loads((self.run/'reply.json').read_text())
                if data['sequence']==self.sequence:
                    if 'error' in data:raise RuntimeError(data['error'])
                    return data['client']
            except (FileNotFoundError,json.JSONDecodeError):pass
            time.sleep(.1)
        raise TimeoutError(kind)
    def check(self,name,condition,detail=None):
        row=dict(check=name,passed=bool(condition),detail=detail);self.results.append(row)
        (self.run/'character-results.json').write_text(json.dumps(self.results,indent=2));print(json.dumps(row),flush=True)
        if not condition:raise AssertionError(name)
    def click(self,x,y,button=0,ticks=4,**values):
        self.send('click',x=x,y=y,button=button,ticks=1)
        return self.send('release',x=x,y=y,button=button,ticks=ticks,**values)
    def char(self,state):return next(w for w in state['workspaceWindows'] if w['kind']=='CHARACTER')
    def page(self,state):return next(p for p in self.char(state)['builtinPages'] if p['type'].endswith('LibzCharacterTabs'))
    def tab(self,index,expected,capture=None):
        state=self.send('wait',ticks=1);b=self.char(state)['bounds']
        state=self.click(b['x']+index*25+12,b['y']-11,ticks=12,**({'capture':capture} if capture else {}))
        self.check('tab '+str(index)+' stays in Character',state['screen'].endswith('InventoryDesktopScreen') and self.page(state)['page'].endswith(expected),self.page(state)['page'])
        return state
    def snapshot(self):
        self.send('snapshot-server');return json.loads((self.run/'server-state.json').read_text())
    def physical(self,snapshot,index):return next(c['item'] for c in snapshot['inventory'] if c['index']==index)
    def equipment_point(self,state,index):
        c=self.char(state)['contentOrigin'];return c['x']+(95 if index==41 else 113)+8,c['y']+62+8
    def inventory_point(self,state,index):
        w=next(w for w in state['workspaceWindows'] if w['kind']=='INVENTORY');c=next(c for c in w['inventoryCells'] if c['inventorySlot']==index);return c['x'],c['y']
    def run_checks(self):
        self.send('gui-scale',scale=2,width=1280,height=900,ticks=8)
        self.send('close');self.send('command',command='gamemode survival UIAudit');self.send('command',command='clear UIAudit')
        self.send('inventory');state=self.send('character')
        b=self.char(state);self.check('LibZ and BackSlot Character contributions loaded',len(b['builtinPages'])>=3,[p['type'] for p in b['builtinPages']])
        if b['locked']=='true':state=self.click(**b['controls']['LOCK'])
        b=self.char(state)['bounds'];x,y=b['x']+32,b['y']+9
        self.send('click',x=x,y=y,button=0,ticks=1);self.send('drag',x=67,y=129,button=0,dx=67-x,dy=129-y,ticks=1)
        state=self.send('release',x=67,y=129,button=0,capture='01-character-inventory-empty')
        self.check('main tab retains Character inventory',self.page(state)['page']=='inventory')
        for index,item in [(9,'minecraft:bow'),(10,'minecraft:iron_sword')]:self.send('command',command='item replace entity UIAudit inventory.'+str(index-9)+' with '+item)
        state=self.send('wait')
        for index,physical,item in [(9,41,'minecraft:bow'),(10,42,'minecraft:iron_sword')]:
            state=self.click(*self.inventory_point(state,index));self.check('pick up '+item,item in state['carried'],state['carried'])
            state=self.click(*self.equipment_point(state,physical));server=self.snapshot()
            self.check('equip physical '+str(physical),item in self.physical(server,physical),self.physical(server,physical))
        state=self.send('capture',capture='02-character-equipped')
        for physical,index,item in [(41,9,'minecraft:bow'),(42,10,'minecraft:iron_sword')]:
            hud=next(s for s in state['hudSlots'] if s['kind']=='PLAYER_INVENTORY' and s['index']==physical)['transform']
            state=self.click(hud['x']+8,hud['y']+8);self.check('HUD pickup '+str(physical),item in state['carried'],state['carried'])
            state=self.click(*self.inventory_point(state,index));server=self.snapshot()
            self.check('HUD and Character share equipment '+str(physical),'minecraft:air' in self.physical(server,physical) and item in self.physical(server,index),self.physical(server,physical))
        self.send('command',command='item replace entity UIAudit inventory.2 with minecraft:diamond 5');state=self.send('wait')
        state=self.click(*self.inventory_point(state,11));state=self.click(*self.equipment_point(state,41));server=self.snapshot()
        self.check('BackSlot rejects unrelated item','minecraft:diamond' in state['carried'] and 'minecraft:air' in self.physical(server,41),state['carried'])
        state=self.click(*self.inventory_point(state,11))
        # A real connected Accessories window must dock above the LibZ strip.
        origin=self.char(state)['contentOrigin'];state=self.click(origin['x']+69,origin['y']+14,ticks=15,capture='03-accessories-above-tabs')
        parent=self.char(state);children=[w for w in state['workspaceWindows'] if 'Accessories' in w['name'] and w['kind']!='CHARACTER']
        self.check('Accessories opens attached panel',bool(children),[w['name'] for w in state['workspaceWindows']])
        child=children[0]['bounds'];self.check('Accessories clears tab strip',child['y']+child['height']<=parent['bounds']['y']-23,dict(parent=parent['bounds'],child=child))
        self.send('command',command='playerstats UIAudit add points 5')
        self.send('progression-probe');before=json.loads((self.run/'progression-state.json').read_text())
        state=self.tab(1,'SkillScreen','04-skills')
        self.check('leaving Inventory closes Accessories',not any('Accessories' in w['name'] for w in state['workspaceWindows']))
        state=self.send('accessories',ticks=15)
        self.check('equipment cannot remain open on a non-inventory tab',not any('Accessories' in w['name'] for w in state['workspaceWindows']) and self.page(state)['page'].endswith('SkillScreen'))
        origin=self.char(state)['contentOrigin'];state=self.click(origin['x']+4+89,origin['y']+4+98)
        self.send('progression-probe');after=json.loads((self.run/'progression-state.json').read_text())
        self.check('native skill upgrade reaches server',after['health']>before['health'] and after['points']<before['points'],dict(before=before,after=after))
        state=self.click(origin['x']+4+23,origin['y']+4+98,capture='05-health-details')
        self.check('skill detail opens inside Character',self.page(state)['page'].endswith('SkillInfoScreen'),self.page(state)['page'])
        state=self.send('key',key=75);self.check('native Back returns to Skills',self.page(state)['page'].endswith('SkillScreen'),self.page(state)['page'])
        state=self.send('gui-scale',scale=3,width=1280,height=720,ticks=8,capture='10-skills-small-viewport')
        b=self.char(state)['bounds']
        self.check('page and tab strip fit a smaller viewport',b['y']>=23 and b['y']+b['height']<=state['guiHeight'] and self.page(state)['scale']<1,dict(bounds=b,height=state['guiHeight'],scale=self.page(state)['scale']))
        field=self.page(state)['widgets'][0];state=self.click(field['x']+field['width']/2,field['y']+field['height']/2)
        self.check('scaled native button retains its hit target',self.page(state)['page'].endswith('SkillInfoScreen'),self.page(state)['page'])
        self.send('key',key=75);state=self.send('gui-scale',scale=2,width=1280,height=900,ticks=8)
        state=self.tab(2,'JobScreen','06-jobs')
        state=self.tab(3,'PartyScreen','07-party')
        field=next(w for w in self.page(state)['widgets'] if 'text' in w)
        state=self.click(field['x']+8,field['y']+7);state=self.send('text',text='Alex')
        state=self.send('keyboard-event',key=69,action=1,ticks=25);self.send('character-event',character=101);state=self.send('keyboard-event',key=69,action=0,capture='08-party-search')
        field=next(w for w in self.page(state)['widgets'] if 'text' in w)
        self.check('E types in embedded Party search',state['screen'].endswith('InventoryDesktopScreen') and field['text']=='Alexe',field)
        state=self.tab(0,'inventory','09-return-to-inventory')
        self.check('return restores Character size',self.char(state)['bounds']['width']==176 and self.char(state)['bounds']['height']==102,self.char(state)['bounds'])
        # Request Party and immediately return before the server can respond.
        b=self.char(state)['bounds'];state=self.send('click-chain',clicks=[dict(x=b['x']+87,y=b['y']-11),dict(x=b['x']+12,y=b['y']-11)],ticks=25)
        self.check('late Party reply cannot reopen abandoned page',state['screen'].endswith('InventoryDesktopScreen') and self.page(state)['page']=='inventory',state['screen'])
        b=self.char(state)['bounds'];party=dict(x=b['x']+87,y=b['y']-11);inventory=dict(x=b['x']+12,y=b['y']-11)
        state=self.send('click-chain',clicks=[party,inventory,party,inventory],ticks=25)
        self.check('repeated late replies cannot replace the selected tab',self.page(state)['page']=='inventory',self.page(state)['page'])
        # Preserve carried items across the internal page switch.
        state=self.click(*self.inventory_point(state,11));state=self.tab(1,'SkillScreen')
        self.check('tab switch preserves carried stack','minecraft:diamond' in state['carried'],state['carried'])
        origin=self.char(state)['contentOrigin'];state=self.click(origin['x']+106,origin['y']+26)
        self.check('hidden Character crafting slots cannot take the carried stack','minecraft:diamond' in state['carried'],state['carried'])
        state=self.tab(0,'inventory');state=self.click(*self.inventory_point(state,11));server=self.snapshot()
        self.check('carried stack returns without loss','Count:5b' in self.physical(server,11),self.physical(server,11))
        b=self.char(state);bounds=b['bounds'];state=self.send('click-chain',clicks=[dict(x=bounds['x']+87,y=bounds['y']-11),b['controls']['CLOSE']],ticks=25)
        self.check('late reply cannot resurrect a closed Character',not any(w['kind']=='CHARACTER' for w in state['workspaceWindows']) and state['screen'].endswith('InventoryDesktopScreen'))
        self.send('close')

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run',type=Path);args=parser.parse_args()
    CharacterChecks(args.run).run_checks()
