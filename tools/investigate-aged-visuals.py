"""Read-only production-code investigation of Aged's reported stale inventory pictures.

Uses a disposable observer client, real desktop callbacks, server snapshots and
settled framebuffer crops. Reference icons come from the same loaded resource packs.
"""
import hashlib,json,re,runpy,time
from pathlib import Path
from PIL import Image,ImageChops

Q=runpy.run_path(str(Path(__file__).with_name('run-aged-character-qa.py')))['CharacterChecks']
PALETTE=['diamond','gold_ingot','iron_ingot','redstone','coal','emerald','oak_planks','cobblestone','stick']

def stack(value):
    item=re.search(r'id:"([^"]+)"',value);count=re.search(r'Count:(-?\d+)b',value)
    item=item[1] if item else 'minecraft:air';count=int(count[1]) if count else 0
    return item,0 if item=='minecraft:air' else count

class Investigation:
    def __init__(self,run):
        self.run=Path(run);self.q=Q(self.run);self.out=self.run/'visual-investigation';self.out.mkdir(exist_ok=True)
        self.refs=json.loads((self.out/'references.json').read_text()) if (self.out/'references.json').exists() else {}
        self.journal=json.loads((self.out/'journal.json').read_text()) if (self.out/'journal.json').exists() else []
    def state(self):return self.q.send('wait',ticks=1)
    def win(self,state,kind=None,contains=None,instance=None):
        return next(w for w in state['workspaceWindows'] if (kind is None or w['kind']==kind) and (contains is None or contains in w['menu']) and (instance is None or w['instance']==instance))
    def cell(self,state,instance,slot=None,physical=None):
        w=self.win(state,instance=instance)
        return next(c for c in w['visibleCells'] if (slot is None or c['slot']==slot) and (physical is None or c['player'] and c['physical']==physical))
    def click(self,state,instance,slot=None,physical=None,button=0,ticks=3):
        c=self.cell(state,instance,slot,physical)
        if not c['top']:raise RuntimeError('Requested cell is covered by another window')
        return self.q.click(c['x']+8,c['y']+8,button=button,ticks=ticks)
    def native_click(self,state,slot=None,physical=None,button=0,ticks=3):
        c=next(c for c in state['nativeCells'] if (slot is None or c['slot']==slot) and (physical is None or c['player'] and c['physical']==physical))
        self.q.send('pointer',x=c['x']+8,y=c['y']+8,ticks=2)
        return self.q.click(c['x']+8,c['y']+8,button=button,ticks=ticks)
    def return_to_desktop(self):
        self.q.send('keyboard-event',key=69,action=1,ticks=1)
        return self.q.send('keyboard-event',key=69,action=0,ticks=5)
    def confirm(self,name,ticks=12):
        state,problems=self.checkpoint(name,ticks)
        if problems:
            state,persistent=self.checkpoint(name+'-settled',ticks=70)
            if persistent:raise RuntimeError('Persistent mismatch at '+name+'; preserving state for investigation')
        return state
    def move(self,instance,x,y):
        state=self.state();w=self.win(state,instance=instance)
        if w['locked']=='true':
            if 'LOCK' in w['controls']:state=self.q.click(**w['controls']['LOCK'])
            else:
                e=w['controls']['ELLIPSIS'];self.q.click(**e);state=self.q.click(e['x']-14,e['y']+17)
            w=self.win(state,instance=instance)
        b=w['bounds'];px,py=b['x']+22,b['y']+9
        self.q.send('click',x=px,y=py,button=0,ticks=1);self.q.send('drag',x=x+22,y=y+9,button=0,dx=x-b['x'],dy=y-b['y'],ticks=1)
        return self.q.send('release',x=x+22,y=y+9,button=0,ticks=3)
    def crop(self,image,state,cell):
        scale=image.width/state['guiWidth'];x,y=cell['x']*scale,cell['y']*scale
        return image.crop((round(x),round(y),round(x+16*scale),round(y+16*scale))).resize((32,32),Image.Resampling.NEAREST)
    def capture(self,name,ticks=10):
        self.q.send('pointer',x=310,y=40,ticks=2)
        state=self.q.send('snapshot-server',ticks=ticks,capture=name)
        return state,json.loads((self.run/'server-state.json').read_text()),Image.open(self.run/'screenshots'/(name+'.png')).convert('RGB')
    def learn(self,name):
        state,server,im=self.capture(name,20)
        w=self.win(state,'INVENTORY')
        for cell in w['visibleCells']:
            if not cell['top']:continue
            key='|'.join(map(str,stack(cell['item'])));tile=self.crop(im,state,cell);digest=hashlib.sha256(tile.tobytes()).hexdigest()
            path=self.out/('ref-'+digest[:16]+'.png');tile.save(path)
            if key not in self.refs:self.refs[key]=[]
            if path.name not in self.refs[key]:self.refs[key].append(path.name)
        (self.out/'references.json').write_text(json.dumps(self.refs,indent=2));print('Learned',len(self.refs),'reference stack appearances',flush=True)
    def checkpoint(self,name,ticks=12):
        state,server,im=self.capture(name,ticks);physical={r['index']:stack(r['item']) for r in server['inventory']};menus={m['id']:m for m in server['menus']}
        problems=[];seen=0;covered=0;unreferenced=set()
        for row in state.get('physicalInventory',[]):
            if stack(row['item'])!=physical[row['index']]:problems.append({'type':'physical/server','physical':row['index'],'client':row['item'],'server':physical[row['index']]})
        carried=state.get('activeMenu',{}).get('carried') if 'nativeCells' in state else state.get('carried')
        cursor=stack(carried) if carried is not None else ('minecraft:air',0)
        if 0 in menus and carried is not None and cursor!=stack(menus[0]['carried']):problems.append({'type':'cursor/server','client':cursor,'server':stack(menus[0]['carried'])})
        all_windows=state['workspaceWindows'] if state['screen'].endswith('InventoryDesktopScreen') else []
        if 'nativeCells' in state:all_windows=[{'name':'maximized-native','menuId':state['nativeMenuId'],'visibleCells':state['nativeCells']}]
        for wi,w in enumerate(all_windows):
            for cell in w.get('visibleCells',[]):
                if not cell['top'] or cell['y']+16>state['guiHeight']-24 or cell['x']<0 or cell['y']<0 or cell['x']+16>state['guiWidth']:continue
                # A cell centre can be uncovered while its edge is hidden by the
                # next window or shadow. Compare only completely exposed wells.
                if any(cell['x']<b['x']+b['width']+2 and cell['x']+16>b['x']-2 and cell['y']<b['y']+b['height']+2 and cell['y']+16>b['y']-2 for b in (later['bounds'] for later in all_windows[wi+1:])):continue
                value=stack(cell['item']);expected=physical.get(cell['physical']) if cell['player'] else None
                if expected is None and w['menuId'] in menus:
                    expected=next((stack(s['item']) for s in menus[w['menuId']]['slots'] if s['slot']==cell['slot']),None)
                if expected is not None and value!=expected:problems.append({'type':'model/server','window':w['name'],'cell':cell,'server':expected})
                seen+=1;key='|'.join(map(str,value));references=self.refs.get(key,[])
                trinket_ghost='TrinketInventory' in cell.get('container','') or w['name']=='maximized-native' and w['menuId']==0 and not cell['player'] and cell['slot']>=46
                if value[1]==0 and (cell.get('ghost') or trinket_ghost):continue
                if not references:unreferenced.add(key);continue
                covered+=1;tile=self.crop(im,state,cell);best=1024
                for ref in references:
                    diff=ImageChops.difference(tile,Image.open(self.out/ref)).convert('L').point(lambda p:255 if p>8 else 0)
                    best=min(best,diff.histogram()[255])
                if best>20:problems.append({'type':'pixels/model','window':w['name'],'cell':cell,'different_pixels':best})
        if cursor[1] and (state['screen'].endswith('InventoryDesktopScreen') or 'nativeCells' in state):
            key='|'.join(map(str,cursor));references=self.refs.get(key,[])
            if references and cursor[0].split(':')[-1] in PALETTE:
                tile=self.crop(im,state,{'x':302,'y':32});best=1024
                for ref in references:
                    expected=Image.open(self.out/ref).convert('RGB');actual=list(tile.getdata());wanted=list(expected.getdata());background=wanted[0]
                    errors=sum(max(abs(a-b) for a,b in zip(color,background))>8 and max(abs(a-b) for a,b in zip(color,actual[i]))>8 for i,color in enumerate(wanted))
                    best=min(best,errors)
                covered+=1
                if best>20:problems.append({'type':'cursor pixels/model','client':cursor,'different_pixels':best})
        record={'checkpoint':name,'sequence':self.q.sequence,'visible_cells':seen,'pixel_comparisons':covered,'unreferenced':sorted(unreferenced),'problems':problems}
        self.journal.append(record);(self.out/'journal.json').write_text(json.dumps(self.journal,indent=2));print(json.dumps({k:v for k,v in record.items() if k!='problems'}), 'problems',len(problems),flush=True)
        if problems:
            (self.out/(name+'-mismatches.json')).write_text(json.dumps({'record':record,'client':state,'server':server},indent=2))
        return state,problems
    def calibrate(self):
        self.q.send('close');self.q.send('command',command='gamemode survival UIAudit');self.q.send('command',command='clear UIAudit');self.q.send('inventory')
        self.learn('reference-empty')
        for batch,counts in enumerate([(1,3,5),(7,16,32),(2,4,64)]):
            for j,count in enumerate(counts):
                for i,item in enumerate(PALETTE):self.q.send('command',command=f'item replace entity UIAudit inventory.{j*9+i} with minecraft:{item} {count}',ticks=1)
            self.learn('reference-'+str(batch))
        return self.checkpoint('calibration-control')

if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('run',type=Path);p.add_argument('--calibrate',action='store_true');args=p.parse_args()
    inv=Investigation(args.run)
    if args.calibrate:inv.calibrate()
