"""Build JSON models/data using UV regions of the unchanged Miguel PNG (no image processing)."""
from pathlib import Path
import json
ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources'
def write(path, value):
    p = ROOT / path; p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n')
def data(path, value): write('data/ovigia/' + path + '.json', value)
def asset(path, value): write('assets/ovigia/' + path + '.json', value)
def tag(path, values):
    p = ROOT / ('data/minecraft/tags/' + path + '.json')
    old = json.loads(p.read_text()) if p.exists() else {'replace':False, 'values':[]}
    old['values'] = list(dict.fromkeys(old['values'] + ['ovigia:' + n for n in values])); write(str(p.relative_to(ROOT)), old)
INGOT = 'barra_de_miguel'
ARMOR = ['capacete_de_miguel','peitoral_de_miguel','calcas_de_miguel','botas_de_miguel']
BLOCKS = ['bloco_de_miguel','minerio_de_miguel','minerio_de_miguel_de_ardosia']
UV = [7.12,1.84,10,7.12]
def cube(start,end,texture='face',uv=UV,cull=False):
    faces = {d:{'texture':'#'+texture,'uv':uv} for d in ['north','south','east','west','up','down']}
    if cull:
        for d in faces: faces[d]['cullface']=d
    return {'from':start,'to':end,'faces':faces}
for n in BLOCKS:
    elements=[cube([0,0,0],[16,16,16],cull=True)]
    textures={'face':'ovigia:entity/miguel','particle':'ovigia:entity/miguel'}
    if n != BLOCKS[0]:
        textures['stone']='minecraft:block/deepslate' if 'ardosia' in n else 'minecraft:block/stone'
        elements=[cube([0,0,0],[16,16,16],'stone',[0,0,16,16],True)]
        # Insets on every face make the ore distinct from the solid storage block.
        for d in ['north','south','east','west','up','down']:
            start,end=[2,2,2],[14,14,14]
            axis=2 if d in ['north','south'] else 0 if d in ['east','west'] else 1
            pos=16.01 if d in ['south','east','up'] else -0.01
            start[axis]=end[axis]=pos
            elements.append({'from':start,'to':end,'faces':{d:{'texture':'#face','uv':UV,'cullface':d}}})
    asset('models/block/'+n,{'parent':'minecraft:block/block','textures':textures,'elements':elements})
    asset('blockstates/'+n,{'variants':{'':{'model':'ovigia:block/'+n}}})
    asset('models/item/'+n,{'parent':'ovigia:block/'+n})
shapes={
INGOT:[([2,5,6],[14,11,10])],
ARMOR[0]:[([3,10,6],[13,14,10]),([3,4,6],[6,10,10]),([10,4,6],[13,10,10])],
ARMOR[1]:[([4,2,6],[12,12,10]),([1,10,6],[4,14,10]),([12,10,6],[15,14,10])],
ARMOR[2]:[([3,11,6],[13,14,10]),([3,2,6],[7,11,10]),([9,2,6],[13,11,10])],
ARMOR[3]:[([2,3,5],[6,11,11]),([10,3,5],[14,11,11])]
}
for n,boxes in shapes.items():
    asset('models/item/'+n,{'parent':'minecraft:block/block','textures':{'face':'ovigia:entity/miguel','particle':'ovigia:entity/miguel'},
        'elements':[cube(a,b) for a,b in boxes], 'display':{'gui':{'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]},
        'ground':{'translation':[0,3,0],'scale':[.5,.5,.5]},
        'firstperson_righthand':{'rotation':[0,-90,25],'translation':[1,3,1],'scale':[.5,.5,.5]},
        'thirdperson_righthand':{'rotation':[0,0,0],'translation':[0,3,0],'scale':[.5,.5,.5]}}})
def unlock(n,ingredient):
    data('advancement/recipes/miguel/'+n,{'parent':'minecraft:recipes/root','criteria':{
        'has_material':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':[ingredient]}]}},
        'has_recipe':{'trigger':'minecraft:recipe_unlocked','conditions':{'recipe':'ovigia:'+n}}},
        'requirements':[['has_material','has_recipe']], 'rewards':{'recipes':['ovigia:'+n]}})
def recipe(n,pattern,output):
    data('recipe/'+n,{'type':'minecraft:crafting_shaped','category':'equipment' if n in ARMOR else 'building',
        'pattern':pattern,'key':{'M':{'item':'ovigia:'+INGOT}},'result':{'id':'ovigia:'+output,'count':1}})
    unlock(n,'ovigia:'+INGOT)
recipe(BLOCKS[0],['MMM','MMM','MMM'],BLOCKS[0])
for n,pattern in zip(ARMOR,[['MMM','M M'],['M M','MMM','MMM'],['MMM','M M','M M'],['M M','M M']]): recipe(n,pattern,n)
data('recipe/barras_do_bloco_de_miguel',{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[{'item':'ovigia:'+BLOCKS[0]}],'result':{'id':'ovigia:'+INGOT,'count':9}})
unlock('barras_do_bloco_de_miguel','ovigia:'+BLOCKS[0])
for n in BLOCKS:
    entry={'type':'minecraft:item','name':'ovigia:'+n}
    if n != BLOCKS[0]:
        entry={'type':'minecraft:alternatives','children':[
            dict(entry,conditions=[{'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[{'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}]),
            {'type':'minecraft:item','name':'ovigia:'+INGOT,'functions':[{'function':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'},{'function':'minecraft:explosion_decay'}]}]}
    pool={'rolls':1,'entries':[entry]}
    if n == BLOCKS[0]: pool['conditions']=[{'condition':'minecraft:survives_explosion'}]
    data('loot_table/blocks/'+n,{'type':'minecraft:block','pools':[pool]})
data('loot_table/entities/vigia',{'type':'minecraft:entity','pools':[{'rolls':1,
    'conditions':[{'condition':'minecraft:killed_by_player'}], 'entries':[{'type':'minecraft:item','name':'ovigia:'+INGOT,'functions':[
    {'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':2,'max':4}},
    {'function':'minecraft:enchanted_count_increase','enchantment':'minecraft:looting','count':{'type':'minecraft:uniform','min':0,'max':1}}]}]}]})
data('worldgen/configured_feature/minerio_de_miguel',{'type':'minecraft:ore','config':{'size':6,'discard_chance_on_air_exposure':0.0,
    'targets':[{'target':{'predicate_type':'minecraft:tag_match','tag':'minecraft:'+tag},'state':{'Name':'ovigia:'+n}}
        for tag,n in [('stone_ore_replaceables',BLOCKS[1]),('deepslate_ore_replaceables',BLOCKS[2])]]}})
data('worldgen/placed_feature/minerio_de_miguel',{'feature':'ovigia:minerio_de_miguel','placement':[
    {'type':'minecraft:count','count':8},{'type':'minecraft:in_square'},
    {'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':-48},'max_inclusive':{'absolute':48}}},
    {'type':'minecraft:biome'}]})
tag('block/mineable/pickaxe',BLOCKS); tag('block/needs_iron_tool',BLOCKS)
for category,n in zip(['head_armor','chest_armor','leg_armor','foot_armor'],ARMOR): tag('item/'+category,[n])
# Vanilla enchantment tags include these equipment tags transitively.
for lang in ['pt_br','en_us']:
    p=ROOT/('assets/ovigia/lang/'+lang+'.json'); values=json.loads(p.read_text())
    for n,label in zip([INGOT]+ARMOR,['Barra de Miguel','Capacete de Miguel','Peitoral de Miguel','Calças de Miguel','Botas de Miguel']): values['item.ovigia.'+n]=label
    for n,label in zip(BLOCKS,['Bloco de Miguel','Minério de Miguel','Minério de Miguel de Ardósia']): values['block.ovigia.'+n]=label
    write(str(p.relative_to(ROOT)),values)
