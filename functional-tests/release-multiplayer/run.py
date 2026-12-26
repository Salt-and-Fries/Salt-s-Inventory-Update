"""Two real client JVMs, exact production server jars, native input and RCON ledgers."""
from pathlib import Path
import argparse
import collections
import hashlib
import importlib.util
import json
import os
import re
import subprocess
import sys
import time
import uuid
import nbtlib

ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
from qa_runtime import runtime_lock

HIDDEN = getattr(subprocess, 'CREATE_NO_WINDOW', 0)
spec=importlib.util.spec_from_file_location('release_remote_rcon',ROOT/'tools/verify-spatial-server.py')
native=importlib.util.module_from_spec(spec);spec.loader.exec_module(native)

def typed_nbt(value):
    """Retain native scalar/array/list types while ignoring compound key order."""
    if isinstance(value,nbtlib.Compound):return ['compound',{str(k):typed_nbt(v) for k,v in sorted(value.items())}]
    if isinstance(value,nbtlib.List):return ['list:'+value.subtype.__name__,[typed_nbt(v) for v in value]]
    if hasattr(value,'tolist'):return [type(value).__name__,value.tolist()]
    return [type(value).__name__,value.unpack()]

def native_items(value):
    result=[]
    for tag in value:
        raw=json.loads(json.dumps(tag.unpack(),default=lambda v:v.tolist()))
        if 'components' in tag:raw['_native_components']=typed_nbt(tag['components'])
        result.append(raw)
    return result

def offline_uuid(name):return uuid.UUID(bytes=hashlib.md5(('OfflinePlayer:'+name).encode()).digest(),version=3)

class Client:
    def __init__(self,name,folder,launch):self.name=name;self.folder=folder;self.launch=launch;self.sequence=0;self.latest={};self.process=None
    def start(self):
        self.log=(self.folder/'launch.log').open('w')
        self.process=subprocess.Popen([self.launch['java'],'@'+self.launch['arguments']],cwd=self.launch['cwd'],
            env={**os.environ,**self.launch['environment']},stdout=self.log,stderr=subprocess.STDOUT,creationflags=HIDDEN)
        deadline=time.monotonic()+240
        while not (self.folder/'ready.json').exists():
            self.alive()
            if time.monotonic()>deadline:raise TimeoutError('Remote login '+self.name)
            time.sleep(.25)
        self.send()
    def alive(self):
        failure=self.folder/'failure.json'
        if failure.exists():raise RuntimeError(failure.read_text())
        if self.process.poll() is not None:raise RuntimeError('Remote client exited '+self.name+' code='+str(self.process.returncode))
    def publish(self,kind='state',**values):
        self.alive();self.sequence+=1;data=dict(sequence=self.sequence,type=kind,ticks=values.pop('ticks',12),**values)
        path=self.folder/'command.tmp';path.write_text(json.dumps(data));path.replace(self.folder/'command.json')
        return data
    def await_reply(self):
        deadline=time.monotonic()+90
        while True:
            self.alive();path=self.folder/'reply.json'
            if path.exists():
                reply=json.loads(path.read_text())
                if reply['sequence']==self.sequence:
                    self.latest=reply['state']
                    with (self.folder/'journal.jsonl').open('a') as stream:
                        stream.write(json.dumps(dict(command=json.loads((self.folder/'command.json').read_text()),reply=reply))+'\n')
                    return self.latest
            if time.monotonic()>deadline:raise TimeoutError('Original remote input decision '+self.name+' '+str(self.sequence))
            time.sleep(.08)
    def send(self,kind='state',**values):self.publish(kind,**values);return self.await_reply()
    def source(self,session=None):
        return next(w for w in self.latest['windows'] if w.get('session') and (session is None or w['session']==session))
    def inventory(self):
        if not any(w['kind']=='PLAYER_INVENTORY' for w in self.latest['windows']):self.send('inventory')
        return next(w for w in self.latest['windows'] if w['kind']=='PLAYER_INVENTORY')
    def slot_command(self,window,index,*,player=False,button=0):
        current=next(w for w in self.latest['windows'] if w['id']==window['id'])
        cell=next(c for c in current['slots'] if c.get('inventorySlot' if player else 'menuSlot')==index)
        return dict(window=window['id'],x=cell['x']+8,y=cell['y']+8,button=button)
    def slot(self,window,index,**values):return self.send('tap',**self.slot_command(window,index,**values))
    def player(self,index,button=0):return self.slot(self.inventory(),index,player=True,button=button)
    def control(self,window,name):
        def find(label):
            current=next(w for w in self.latest['windows'] if w['id']==window['id'])
            return next((c for c in current['controls'] if c['control']==label),None)
        chosen=find(name)
        if chosen is None:
            more=find('ELLIPSIS');assert more,'Control missing without overflow menu: '+name
            self.send('tap',window=window['id'],x=more['x']+more['width']/2,y=more['y']+more['height']/2)
            chosen=find(name)
        assert chosen,'Native control not visible: '+name
        return self.send('tap',window=window['id'],x=chosen['x']+chosen['width']/2,y=chosen['y']+chosen['height']/2)
    def finish(self):
        try:
            if self.process and self.process.poll() is None:
                self.publish('finish')
                self.process.wait(timeout=60)
            if self.process and self.process.returncode != 0:
                raise RuntimeError('Remote client nonzero exit ' + self.name)
        finally:
            # A failed publish (for example, a fixture error already on disk)
            # must not leave the client running during server shutdown.
            if self.process and self.process.poll() is None:
                self.process.kill()
                self.process.wait(timeout=10)
            if hasattr(self, 'log'):
                self.log.close()

class Campaign:
    def __init__(self,folder):
        self.folder=folder;self.manifest=json.loads((folder/'manifest.json').read_text());self.checks=[];self.clients={};self.server=None;self.commands=[]
        assert self.manifest['status']=='prepared-not-run','Use a fresh prepared campaign'
        self.manifest.update(status='running',started=time.time());self.save()
    def save(self):
        (self.folder/'manifest.json').write_text(json.dumps({**self.manifest,'checks':self.checks},indent=2)+'\n')
    def expect(self,name,condition,**details):
        self.checks.append(dict(name=name,passed=bool(condition),**details));self.save();assert condition,name
        print('PASS',name,flush=True)
    def command(self,text):
        rcon=native.Rcon();rcon.port=25588;rcon.password='release-local-qa-only';rcon.command_timeout=60
        with rcon as connection:result=connection.command(text)
        self.commands.append(dict(command=text,result=result));(self.folder/'rcon-journal.json').write_text(json.dumps(self.commands,indent=2)+'\n')
        return result
    def nbt(self,text):
        result=self.command(text);prefix,separator,value=result.partition(': ')
        if not separator:raise AssertionError(result)
        return native_items(nbtlib.parse_nbt(value))
    def inventory(self,name):return self.nbt('data get entity '+name+' Inventory')
    def block(self,x=8,y=65,z=8):return self.nbt(f'data get block {x} {y} {z} Items')
    def dropped_stack(self, item):
        result=self.command('data get entity @e[type=minecraft:item,nbt={Item:{id:"'+item+'"}},limit=1] Item')
        if result.startswith('No entity was found'):return []
        prefix,separator,value=result.partition(': ');assert separator,result
        return native_items([nbtlib.parse_nbt(value)])
    @staticmethod
    def counts(items):
        counts=collections.Counter()
        for stack in items:counts[stack['id']]+=int(stack.get('count',stack.get('Count',0)))
        return counts
    def open(self,client,x=8,y=65,z=8):
        old={w['id'] for w in client.latest.get('windows',[])}
        client.send('use-block',x=x,y=y,z=z,ticks=24)
        return next(w for w in client.latest['windows'] if w.get('session') and w['id'] not in old)
    def start(self):
        sources=[Path(__file__),Path(__file__).with_name('prepare.py'),Path(__file__).with_name('RemoteClient.java'),Path(__file__).with_name('AtomicObservation.java')]
        self.manifest['qa_inputs']={str(p.relative_to(ROOT)):hashlib.sha256(p.read_bytes()).hexdigest() for p in sources}
        self.expect('prepared-client-source-is-the-reviewed-current-observer',
            hashlib.sha256(Path(__file__).with_name('RemoteClient.java').read_bytes()).hexdigest()==self.manifest['source_sha256'])
        self.expect('dedicated-server-contains-no-QA-mod',
            {p.name for p in (Path(self.manifest['launches']['server']['cwd'])/'mods').glob('*.jar')}
            =={s['filename'] for s in self.manifest['subjects'] if s['profile']=='server'})
        for subject in self.manifest['subjects']:
            launch=self.manifest['launches'][subject['profile']];path=Path(launch['cwd'])/'mods'/subject['filename']
            self.expect('exact-'+subject['profile']+'-'+subject['family'],hashlib.sha256(path.read_bytes()).hexdigest()==subject['sha256']
                and hashlib.sha256(Path(subject['file']).read_bytes()).hexdigest()==subject['sha256'])
        launch=self.manifest['launches']['server'];self.server_log=(self.folder/'server/launch.log').open('w')
        self.server=subprocess.Popen([launch['java'],'@'+launch['arguments']],cwd=launch['cwd'],stdout=self.server_log,stderr=subprocess.STDOUT,creationflags=HIDDEN)
        deadline=time.monotonic()+180
        while not re.search(r'Done \([^)]+\)!',(self.folder/'server/launch.log').read_text(errors='replace')):
            if self.server.poll() is not None:raise RuntimeError('Dedicated server exited before readiness')
            if time.monotonic()>deadline:raise TimeoutError('Production dedicated server readiness')
            time.sleep(.25)
        for name in ['a','b']:
            client=Client(name,self.folder/name,self.manifest['launches'][name]);self.clients[name]=client;client.start()
        self.expect('two-real-separate-clients-share-one-dedicated-server','2 of a max' in self.command('list')
            and all(c.latest['dedicated'] and c.latest['serverSessions'] for c in self.clients.values()))
        # Modern dedicated servers do not retain spawn chunks before anyone
        # joins. Establish fixtures only after ordinary login loads the area.
        for command in ['time set day','weather clear','fill 0 64 0 20 64 20 minecraft:stone',
                        'setblock 8 65 8 minecraft:barrel','setblock 10 65 8 minecraft:barrel','setblock 12 65 8 minecraft:furnace']:
            result=self.command(command)
            self.expect('native-world-setup-'+command.split(' ')[0],not any(text in result.lower() for text in ['not loaded','incorrect argument','not a container']))
        for name in ['SIUPlayerA','SIUPlayerB']:
            self.command(f'gamemode survival {name}');self.command(f'tp {name} 9.5 65 10.5 180 0');self.command(f'clear {name}')
        for client in self.clients.values():client.send(ticks=16)
    def lootr(self):
        """Two independent owners of the same physical trapped chest."""
        a, b = self.clients['a'], self.clients['b']
        self.command('setblock 8 65 8 lootr:trapped_chest{LootTable:"minecraft:chests/simple_dungeon",LootTableSeed:456123L}')
        self.command('setblock 7 65 8 minecraft:redstone_wire')
        a.send(ticks=16)
        b.send(ticks=16)

        def signal(name, strength):
            result = self.command('execute if block 8 65 8 lootr:trapped_chest '
                                  f'if block 7 65 8 minecraft:redstone_wire[power={strength}] run list')
            self.expect('lootr-' + name, '2 of a max' in result, strength=strength, result=result)

        def contents(client, window):
            slots = client.source(window['session'])['slots']
            cells = {s['menuSlot']: s['stack'] for s in slots}
            if len(slots) != 27 or cells.keys() != set(range(27)):
                raise AssertionError('Incomplete Lootr storage grid ' + str(sorted(cells)))
            return {i: item for i, item in cells.items() if item['count']}

        def withdraw(client, window, before):
            index = min(before)
            item = before.pop(index)
            client.slot(window, index)
            self.expect('lootr-' + client.name + '-cursor', client.latest['cursor'] == item)
            client.player(9)
            client.send(ticks=15)
            self.expect('lootr-' + client.name + '-saved',
                        not client.latest['cursor']['count'] and contents(client, window) == before)
            return item

        signal('idle', 0)
        wa = self.open(a)
        signal('first-opener', 1)
        wb = self.open(b)
        signal('second-opener', 2)
        first, peer = contents(a, wa), contents(b, wb)
        self.expect('lootr-two-real-personal-menus',
                    wa['menu'] == wb['menu'] == 'minecraft:generic_9x3' and first and peer
                    and wa['sessionToken'] != wb['sessionToken'])

        saved_a = withdraw(a, wa, first)
        b.send(ticks=15)
        self.expect('lootr-first-withdrawal-preserves-peer', contents(b, wb) == peer)
        saved_b = withdraw(b, wb, peer)
        a.send(ticks=15)
        self.expect('lootr-peer-withdrawal-preserves-first', contents(a, wa) == first)
        a.send('close-all', ticks=22)
        signal('peer-still-viewing', 1)
        b.send('close-all', ticks=22)
        signal('zero-openers-after-both-close', 0)

        # Reopen in the opposite order so the last viewer cannot become the shared owner.
        wb = self.open(b)
        wa = self.open(a)
        signal('both-reopened', 2)
        self.expect('lootr-both-personal-inventories-persist',
                    contents(a, wa) == first and contents(b, wb) == peer)
        b.send('close-all', ticks=22)
        signal('first-still-viewing', 1)
        a.send('close-all', ticks=22)
        signal('closed-after-reopening', 0)

        def retained(client, player, item):
            stored = client.latest['inventory'][9]
            return (not client.latest['cursor']['count'] and not client.latest['windows']
                    and all(stored[key] == value for key, value in item.items())
                    and self.counts(self.inventory(player)) == {item['item']: item['count']})

        self.expect('lootr-two-authoritative-player-stacks',
                    retained(a, 'SIUPlayerA', saved_a) and retained(b, 'SIUPlayerB', saved_b)
                    and '2 of a max' in self.command('execute unless entity @e[type=minecraft:item] run list'))

    def fly(self):
        """Two production clients, one shared toolbox and two independent cannon owners."""
        a, b = self.clients['a'], self.clients['b']
        copper = 'minecraft:copper_ingot'
        self.command('setblock 8 65 8 create:red_toolbox')
        self.command('item replace entity SIUPlayerA inventory.0 with ' + copper + ' 5')
        a.send(ticks=20)
        b.send(ticks=20)
        wa, wb = self.open(a), self.open(b)
        self.expect('fly-both-clients-open-the-publisher-toolbox',
                    wa['menu'] == wb['menu'] == 'salts_inventory_compat:create_fly/toolbox'
                    and wa['sessionToken'] != wb['sessionToken'])
        a.player(9)
        a.slot(wa, 0)
        self.expect('fly-deposit-leaves-owner-inventory-and-cursor',
                    not a.latest['cursor']['count'] and not self.counts(self.inventory('SIUPlayerA'))[copper])
        b.send('close-all', ticks=20)
        wb = self.open(b)
        def drawer(client, window):
            return next(slot['stack'] for slot in client.source(window['session'])['slots']
                        if slot['menuSlot'] == 0)
        self.expect('fly-peer-sees-deposit-after-reopen',
                    drawer(b, wb)['count'] == 5 and drawer(b, wb)['item'] == copper)
        delayed = b.latest['delayedWrites']
        for client, window in ((a, wa), (b, wb)):
            client.publish('tap', **client.slot_command(window, 0), ticks=24)
        a.await_reply()
        b.await_reply()
        amounts = [c.latest['cursor']['count'] for c in (a, b)]
        self.expect('fly-single-winner-under-delayed-delivery',
                    sorted(amounts) == [0, 5] and b.latest['delayedWrites'] > delayed)
        winner = (a, b)[amounts.index(5)]
        winner.player(10)
        for client in (a, b):
            client.send('close-all', ticks=20)
        reopened = self.open(a)
        stock = self.counts(self.inventory('SIUPlayerA')) + self.counts(self.inventory('SIUPlayerB'))
        self.expect('fly-competing-pickup-returns-five-ingots-once',
                    stock[copper] == 5 and not drawer(a, reopened)['count']
                    and not self.dropped_stack(copper) and all(not c.latest['cursor']['count'] for c in (a, b)))
        a.send('close-all')
        for x in (8, 10):
            self.command(f'setblock {x} 65 8 create:schematicannon')
        a.send(ticks=16)
        b.send(ticks=16)
        wa, wb = self.open(a), self.open(b, 10)
        self.expect('fly-both-cannons-open', wa['menu'] == wb['menu'] == 'salts_inventory_compat:create_fly/schematicannon')

        def options(x):
            reply = self.command(f'data get block {x} 65 8 Options')
            _, separator, value = reply.partition(': ')
            if not separator:
                raise AssertionError(reply)
            return nbtlib.parse_nbt(value).unpack()

        first, second = options(8), options(10)
        # The cannon's title begins two pixels above its native body coordinates.
        for x in (17, 120):
            state = b.source(wb['session'])['state']
            b.send('tap', window=wb['id'], x=state['x'] + x, y=state['y'] + 122, ticks=20)
        updated = options(10)
        self.expect('fly-dedicated-cannon-updates-only-the-addressed-block',
                    options(8) == first and bool(updated.get('skip_missing')) != bool(second.get('skip_missing'))
                    and {k: v for k, v in updated.items() if k != 'skip_missing'}
                    == {k: v for k, v in second.items() if k != 'skip_missing'})
        for client in (a, b):
            client.send('close-all')
        self.expect('fly-closing-does-not-undo-the-server-action',
                    options(10) == updated and options(8) == first and
                    all(not any(w.get('session') for w in c.latest['windows']) for c in (a, b)))

    def execute(self):
        a,b=self.clients['a'],self.clients['b']
        marker='minecraft:diamond[minecraft:custom_data={siu_remote:42,nested:{text:"all components",values:[I;1,2,3]}}]'
        self.command('item replace block 8 65 8 container.0 with '+marker+' 32')
        original=self.block()[0];wa=self.open(a);wb=self.open(b)
        self.expect('different-owners-can-have-equal-session-and-slot-indices-with-distinct-tokens',wa['session']==wb['session']
            and wa['sessionToken']!=wb['sessionToken'] and any(c['menuSlot']==0 for c in wa['slots']) and any(c['menuSlot']==0 for c in wb['slots']))
        a.send('move',window=wa['id'],x=32,y=40);b.send('move',window=wb['id'],x=120,y=50)
        wa=a.source(wa['session']);wb=b.source(wb['session'])
        self.expect('independent-players-move-their-real-window-hit-areas',wa['state']['x']==32 and wb['state']['x']==120)
        b.send('forged-close',connectionNonce=b.latest['connectionNonce'],session=wa['session'],sessionToken=wa['sessionToken'])
        a.send();self.expect('another-players-token-cannot-close-either-equal-numbered-source',
            any(w['id']==wa['id'] for w in a.latest['windows']) and any(w['id']==wb['id'] for w in b.latest['windows']))
        b.send('forged-close',connectionNonce=a.latest['connectionNonce'],session=wb['session'],sessionToken=wb['sessionToken'])
        self.expect('foreign-connection-nonce-cannot-close-the-current-owners-source',any(w['id']==wb['id'] for w in b.latest['windows']))
        delayed_before = b.latest['delayedWrites']
        a.publish('tap',**a.slot_command(wa,0));b.publish('tap',**b.slot_command(wb,0));a.await_reply();b.await_reply()
        self.expect('remote-input-uses-real-delayed-channel', b.latest['delayedWrites'] > delayed_before,
                    delay_ms=int(b.launch['environment']['SIU_REMOTE_LATENCY_MS']),
                    delivered=b.latest['delayedWrites'] - delayed_before)
        amounts=[c.latest['cursor']['count'] for c in [a,b]]
        self.expect('concurrent-withdrawal-has-one-winner-and-no-duplicated-cursor',sorted(amounts)==[0,32] and not self.block())
        winner,other=(a,b) if amounts[0]==32 else (b,a);winner.player(9)
        self.expect('authoritative-server-ledger-has-exactly-one-complete-withdrawn-stack',
            self.counts(self.inventory('SIUPlayerA'))+self.counts(self.inventory('SIUPlayerB'))=={'minecraft:diamond':32})
        owned=(self.inventory('SIUPlayerA')+self.inventory('SIUPlayerB'))[0]
        self.expect('concurrent-transfer-preserves-all-native-item-components',owned['_native_components']==original['_native_components'])
        winner.player(9);ws=winner.source();winner.slot(ws,0,button=1);winner.slot(ws,1)
        split=self.block();self.expect('native-right-and-left-deposits-preserve-exact-split-and-components',
            sorted(int(s['count']) for s in split)==[1,31] and all(s['_native_components']==original['_native_components'] for s in split))
        other.send();other.slot(other.source(),1,button=1);other.player(10)
        winner.slot(winner.source(),0);winner.player(10)
        self.expect('cross-player-split-pickup-conserves-all-items-on-the-server',
            self.counts(self.block())+self.counts(self.inventory('SIUPlayerA'))+self.counts(self.inventory('SIUPlayerB'))=={'minecraft:diamond':32})
        self.command('item replace block 8 65 8 container.10 with minecraft:dirt 16')
        self.command('item replace block 8 65 8 container.12 with minecraft:dirt 32')
        a.send(ticks=16);a.control(a.source(wa['session']),'SORT_INVENTORY')
        sorted_stock=self.block()
        self.expect('real-sort-control-merges-native-stock-without-changing-metadata-or-another-player',
            self.counts(sorted_stock)=={'minecraft:diamond':15,'minecraft:dirt':48}
            and sum(s['id']=='minecraft:dirt' for s in sorted_stock)==1
            and next(s for s in sorted_stock if s['id']=='minecraft:diamond')['_native_components']==original['_native_components'])
        # Native output slots are shared too. World setup supplies a completed
        # output, not a fake recipe provider or a direct output pickup.
        self.command('item replace block 12 65 8 container.2 with minecraft:iron_ingot 7')
        fa=self.open(a,12);fb=self.open(b,12)
        a.publish('tap',**a.slot_command(fa,2));b.publish('tap',**b.slot_command(fb,2));a.await_reply();b.await_reply()
        amounts=[c.latest['cursor']['count'] for c in [a,b]]
        self.expect('simultaneous-native-output-pickup-is-linearized-on-the-dedicated-server',sorted(amounts)==[0,7] and not self.block(12))
        output_owner=a if amounts[0]==7 else b;output_owner.player(12)
        self.expect('shared-output-is-owned-once-after-settlement',
            (self.counts(self.inventory('SIUPlayerA'))+self.counts(self.inventory('SIUPlayerB')))['minecraft:iron_ingot']==7)
        # A carried withdrawal must survive the actual connection ending.
        self.command('item replace block 10 65 8 container.0 with minecraft:gold_ingot[minecraft:custom_data={disconnect_marker:91}] 5')
        gold_original=self.block(10)[0]
        isolated=self.open(a,10);a.slot(isolated,0)
        self.expect('disconnect-fixture-is-a-real-native-withdrawal',a.latest['cursor']['count']==5 and not self.block(10))
        self.command('tp SIUPlayerB 13.5 65 13.5 180 0')
        a.finish();self.expect('other-player-remains-connected-after-owner-disconnect','1 of a max' in self.command('list') and b.send()['connected'])
        self.command('save-all flush')
        # Minecraft 26.3 moved player data to players/data. Vanilla settles a
        # disconnected player's cursor by dropping it, rather than inserting
        # it into the offline inventory. Count the authoritative native drop.
        player_file=Path(self.manifest['launches']['server']['cwd'])/'world/players/data'/(str(offline_uuid('SIUPlayerA'))+'.dat')
        saved=nbtlib.load(player_file).unpack().get('Inventory',[]);drop=self.dropped_stack('minecraft:gold_ingot')
        self.expect('disconnect-settles-the-carried-stack-once-through-the-native-drop-rule',
            self.counts(saved)['minecraft:gold_ingot']==0 and self.counts(self.inventory('SIUPlayerB'))['minecraft:gold_ingot']==0
            and self.counts(drop)['minecraft:gold_ingot']==5 and drop[0]['_native_components']==gold_original['_native_components'])
        self.manifest['disconnect_settlement']=dict(native_behavior='Vanilla drops the carried stack on disconnect; it is absent from the saved player inventory.',
            saved_player_file=str(player_file),saved_player_sha256=hashlib.sha256(player_file.read_bytes()).hexdigest(),dropped_stack=drop);self.save()
        reconnect=Client('a-reconnect',self.folder/'a-reconnect',self.manifest['launches']['a-reconnect']);self.clients['a-reconnect']=reconnect;reconnect.start()
        self.expect('reconnect-restores-the-same-player-with-no-duplicate-cursor',
            sum(s['count'] for s in reconnect.latest['inventory'] if s['item']=='minecraft:gold_ingot')==0
            and reconnect.latest['cursor']['count']==0 and '2 of a max' in self.command('list'))
        self.command('tp SIUPlayerA 9.5 65 7 180 0');reconnect.send(ticks=50)
        restored=self.inventory('SIUPlayerA')
        self.expect('reconnected-owner-recovers-the-native-dropped-stack-once-with-complete-components',
            self.counts(restored)['minecraft:gold_ingot']==5 and not self.dropped_stack('minecraft:gold_ingot')
            and next(s for s in restored if s['id']=='minecraft:gold_ingot')['_native_components']==gold_original['_native_components'])
        invalidated=self.open(reconnect,10);survivor=self.open(reconnect)
        self.command('setblock 10 65 8 minecraft:air');reconnect.send(ticks=40)
        self.expect('native-source-invalidation-closes-only-that-source',
            not any(w['id']==invalidated['id'] for w in reconnect.latest['windows'])
            and any(w['id']==survivor['id'] for w in reconnect.latest['windows']))
        final=self.counts(self.block())+self.counts(self.inventory('SIUPlayerA'))+self.counts(self.inventory('SIUPlayerB'))
        self.expect('final-server-ledger-preserves-all-three-owned-item-families',
            final=={'minecraft:diamond':32,'minecraft:dirt':48,'minecraft:iron_ingot':7,'minecraft:gold_ingot':5},ledger=dict(final))
        self.lifecycle(reconnect, b, final)
        self.shared_recipe_preview(reconnect, b, final)

    def lifecycle(self, owner, peer, expected):
        """Replace the client player while the source is open, then travel and return."""
        def inventory_snapshot():
            return sorted((int(stack['Slot']), stack['id'], stack['count'], stack.get('_native_components'))
                          for stack in self.inventory('SIUPlayerA'))

        def transition(label, world, action):
            before = owner.latest['playerGeneration']
            self.expect(label + '-starts-with-live-source', any(w.get('session') for w in owner.latest['windows']))
            self.command(action)
            deadline = time.monotonic() + 80
            while True:
                state = owner.send(ticks=10)
                if (state.get('alive') and state['dimension'] == world and state['playerGeneration'] > before
                        and state['serverSessions'] and state['screen'] == 'none'):
                    break
                if time.monotonic() > deadline:
                    raise TimeoutError(f"{label} failed to settle in {world}, last state {state.get('screen')}")
            # Inspect a fresh desktop as well. A closed screen alone does not prove
            # the old source has been retired.
            owner.inventory()
            self.expect(label + '-discards-old-window-and-cursor',
                        not any(w.get('session') for w in owner.latest['windows'])
                        and owner.latest['cursor']['count'] == 0)
            self.expect(label + '-preserves-typed-inventory', inventory_snapshot() == original)
            owner.send('close-all')

        original = inventory_snapshot()
        self.command('gamerule minecraft:keep_inventory true')
        self.command('gamerule minecraft:immediate_respawn true')
        self.command('spawnpoint SIUPlayerA 9 65 10')
        transition('respawn', 'minecraft:overworld', 'kill SIUPlayerA')
        self.command('tp SIUPlayerA 9.5 65 10.5 180 0')
        owner.send(ticks=25)
        self.open(owner)
        # Stand above the solid Nether roof for the round trip.
        transition('change-dimension', 'minecraft:the_nether',
                   'execute in minecraft:the_nether run tp SIUPlayerA 9.5 129 10.5')
        self.command('execute in minecraft:overworld run tp SIUPlayerA 9.5 65 10.5 180 0')
        deadline = time.monotonic() + 80
        while True:
            state = owner.send(ticks=10)
            if state.get('dimension') == 'minecraft:overworld' and state['screen'] == 'none' and state['serverSessions']:
                break
            if time.monotonic() > deadline:
                raise TimeoutError('Return to the overworld failed')
        reopened = self.open(owner)
        self.expect('fresh-window-after-death-and-dimension-roundtrip',
                    bool(reopened['slots']) and owner.latest['cursor']['count'] == 0 and peer.send()['connected'])
        self.expect('roundtrip-conserves-both-players-and-shared-storage',
                    inventory_snapshot() == original and self.counts(self.block())
                    + self.counts(self.inventory('SIUPlayerA')) + self.counts(self.inventory('SIUPlayerB')) == expected)

    def shared_recipe_preview(self, owner, peer, expected):
        """Lose access to a borrowed ingredient source while the native 2x2 grid stays open."""
        planks = 'minecraft:oak_planks'
        table = 'minecraft:crafting_table'
        for client in (owner, peer):
            client.send('close-all')
        self.command('tp SIUPlayerA 9.5 65 10.5 180 0')
        self.command('tp SIUPlayerB 8.5 65 10.5 180 0')
        self.command('setblock 7 65 12 minecraft:barrel')
        self.command('item replace block 7 65 12 container.0 with minecraft:oak_planks 8')
        self.command('recipe give SIUPlayerA minecraft:crafting_table')
        source = self.open(owner, 7, 65, 12)
        other = self.open(peer, 7, 65, 12)

        def stock(count):
            # Read the same peer window every time. Reopening it would mask a lost update.
            peer.send()
            window = peer.source(other['session'])
            slot = next(cell['stack'] for cell in window['slots'] if cell['menuSlot'] == 0)
            return (window['id'] == other['id'] and slot['item'] == planks and slot['count'] == count
                    and self.counts(self.block(7, 65, 12)) == {planks: count})

        def character():
            return next(w for w in owner.latest['windows'] if w['kind'] == 'CHARACTER')

        def stage(label):
            owner.send('preview-crafting-table', ticks=30)
            preview = character()['preview']
            self.expect(label, preview['active'] and not preview['interrupted'] and not preview['ghosts']
                        and len(preview['inputs']) == 4
                        and all(s['item'] == planks and s['count'] == 1 for s in preview['inputs'])
                        and preview['output']['item'] == table and preview['output']['count'] == 1
                        and stock(4) and not self.counts(self.inventory('SIUPlayerA'))[planks])

        def cleared(interrupted):
            preview = character()['preview']
            return (not preview['active'] and preview['interrupted'] == interrupted and not preview['ghosts']
                    and not any(s['count'] for s in preview['inputs']) and not preview['output']['count']
                    and not owner.latest['cursor']['count'])

        self.expect('shared-recipe-stock-starts-visible-to-both-players', stock(8)
                    and any(c['menuSlot'] == 0 and c['stack']['item'] == planks and c['stack']['count'] == 8
                            for c in source['slots']))
        stage('recipe-preview-borrows-four-real-planks-from-peer-visible-stock')
        owner.send('end-preview', window=character()['id'], ticks=20)
        self.expect('cancelled-preview-returns-all-planks-to-the-live-source',
                    cleared(False) and stock(8) and not self.counts(self.inventory('SIUPlayerA'))[planks])
        stage('repeated-preview-borrows-only-once')
        # Only A loses access by distance. B and the barrel stay in place.
        self.command('tp SIUPlayerA 19.5 65 12.5 180 0')
        owner.send(ticks=32)
        self.expect('lost-barrel-access-interrupts-preview-and-settles-borrowed-items-once',
                    not any(w.get('session') == source['session'] for w in owner.latest['windows'])
                    and cleared(True) and stock(4) and self.counts(self.inventory('SIUPlayerA'))[planks] == 4)
        peer.slot(other, 0)
        peer.player(13)
        owner.send()
        a = self.counts(self.inventory('SIUPlayerA'))
        b = self.counts(self.inventory('SIUPlayerB'))
        self.expect('remaining-viewer-can-withdraw-after-peer-access-loss',
                    a[planks] == b[planks] == 4 and not self.block(7, 65, 12)
                    and a + b + self.counts(self.block()) == expected + collections.Counter({planks: 8})
                    and not self.dropped_stack(planks) and not self.dropped_stack(table)
                    and cleared(True) and not peer.latest['cursor']['count'])
        owner.send('end-preview', window=character()['id'])

    def close(self):
        failures=[]
        for client in self.clients.values():
            try:client.finish()
            except Exception as error:failures.append(str(error))
        if self.server and self.server.poll() is None:
            try:self.command('stop');self.server.wait(timeout=90)
            except Exception as error:
                failures.append(str(error))
                self.server.kill()
                self.server.wait(timeout=10)
        if hasattr(self,'server_log'):self.server_log.close()
        if failures:raise RuntimeError('; '.join(failures))

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--run',required=True);args=parser.parse_args()
    assert all(c in 'abcdefghijklmnopqrstuvwxyz0123456789-' for c in args.run)
    campaign=Campaign(ROOT/'output/release-readiness'/args.run)
    with runtime_lock(ROOT):
        try:
            campaign.start()
            if campaign.manifest.get('mode') == 'fly':
                campaign.fly()
            elif campaign.manifest.get('mode') == 'lootr':
                campaign.lootr()
            else:
                campaign.execute()
            campaign.close()
            server_log=(campaign.folder/'server/launch.log').read_text(errors='replace')
            campaign.expect('production-server-stops-without-caught-SIU-integration-or-client-class-failures',
                'Unable to initialize optional integration' not in server_log and 'Attempted to load class' not in server_log
                and 'Mixin apply failed' not in server_log and campaign.server.returncode==0)
            campaign.expect('QA-source-inputs-remained-unchanged-through-the-campaign',all(
                hashlib.sha256((ROOT/path).read_bytes()).hexdigest()==fingerprint for path,fingerprint in campaign.manifest['qa_inputs'].items()))
            campaign.manifest.update(status='passed',finished=time.time());campaign.save()
        except Exception as error:
            campaign.manifest.update(status='failed',error=repr(error),finished=time.time());campaign.save()
            try:campaign.close()
            except Exception as cleanup:campaign.manifest['cleanup_error']=repr(cleanup);campaign.save()
            raise

if __name__=='__main__':main()
