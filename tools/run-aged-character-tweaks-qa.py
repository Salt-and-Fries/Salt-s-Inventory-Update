"""Focused native-layout, NutritionZ and frameless-page gameplay checks for Aged."""
import argparse,json,runpy
from pathlib import Path

CharacterChecks=runpy.run_path(str(Path(__file__).with_name('run-aged-character-qa.py')))['CharacterChecks']

def nutrition_checks(q,with_tabs=True):
    q.send('inventory');state=q.send('character')
    # Fresh Character placement can overlap the detached hotbar. Move this test
    # surface into clear space before addressing its lower-row controls.
    character=q.char(state)
    if character['locked']=='true':state=q.click(**character['controls']['LOCK'])
    b=q.char(state)['bounds'];x,y=b['x']+32,b['y']+9
    q.send('click',x=x,y=y,button=0,ticks=1)
    q.send('drag',x=67,y=129,button=0,dx=67-x,dy=129-y,ticks=1)
    state=q.send('release',x=67,y=129,button=0)
    origin=q.char(state)['contentOrigin']
    # The former book location now belongs to the real bow slot. The book is beyond both wells.
    if with_tabs:
        state=q.click(origin['x']+157,origin['y']+70,capture='15-recipe-book-moved')
        # Aged configures EMI to replace vanilla book opening with Toggle Craftables.
        q.check('moved book click reaches native recipe component',q.char(state)['recipeBookInitialized'] and q.char(state)['recipeBookTarget']['hit'])
        state=q.click(origin['x']+157,origin['y']+70)
        q.check('moved book target stays clear of equipment',not q.char(state)['recipeBookTarget']['owned'])
        state=q.send('capture',capture='11-character-final-layout')
        # A non-inventory page must also close any connected equipment.
        state=q.click(origin['x']+69,origin['y']+14,ticks=12)
    state=q.click(origin['x']+166,origin['y']+9,ticks=20,capture='12-nutrition')
    q.check('food icon opens native Nutrition inside Character',state['screen'].endswith('InventoryDesktopScreen') and q.page(state)['page']=='net.nutritionz.screen.NutritionScreen',q.page(state))
    q.check('nutrition uses compact native dimensions',q.char(state)['bounds']['width']==184 and q.char(state)['bounds']['height']==170,q.char(state)['bounds'])
    q.check('nutrition closes connected equipment',not any('Accessories' in w['name'] for w in state['workspaceWindows']))
    q.send('nutrition-probe');server=json.loads((q.run/'nutrition-state.json').read_text())
    q.check('all five live nutrition values match server',state.get('nutritionLevels')==server['levels'],dict(client=state.get('nutritionLevels'),server=server['levels']))
    origin=q.char(state)['contentOrigin']
    state=q.click(origin['x']+14,origin['y']+15,capture='13-nutrition-native-back')
    q.check('native nutrition back arrow restores Character',q.page(state)['page']=='inventory' and q.char(state)['bounds']['height']==102)
    origin=q.char(state)['contentOrigin'];state=q.click(origin['x']+166,origin['y']+9)
    state=q.send('key',key=69)
    q.check('nutrition inventory key restores Character without replacing desktop',state['screen'].endswith('InventoryDesktopScreen') and q.page(state)['page']=='inventory',state['screen'])
    if with_tabs:
        origin=q.char(state)['contentOrigin'];q.click(origin['x']+166,origin['y']+9)
        q.tab(2,'JobScreen','14-nutrition-to-jobs')
        q.tab(0,'inventory')
    q.send('close')

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('run',type=Path);parser.add_argument('--nutrition-only',action='store_true');args=parser.parse_args()
    q=CharacterChecks(args.run)
    if not args.nutrition_only:q.run_checks()
    nutrition_checks(q,not args.nutrition_only)
