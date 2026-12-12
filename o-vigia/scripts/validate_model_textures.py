"""Check mod model texture files AND their registration in the block/item atlas.
Usage: python3 scripts/validate_model_textures.py build/libs/miguel-exe-VERSION.jar
The default vanilla atlas registers block/ and item/ directories, not entity/.
"""
import json
import sys
import zipfile

def validate(jar):
    with zipfile.ZipFile(jar) as z:
        names=set(z.namelist())
        registered=set()
        atlas='assets/minecraft/atlases/blocks.json'
        if atlas in names:
            for source in json.loads(z.read(atlas))['sources']:
                if source['type'] in ('single','minecraft:single'):
                    resource=source['resource']
                    registered.add(source.get('sprite',resource))
                    namespace,path=resource.split(':',1) if ':' in resource else ('minecraft',resource)
                    assert f'assets/{namespace}/textures/{path}.png' in names,resource
        checked=0
        for name in sorted(names):
            if not name.startswith('assets/ovigia/models/') or not name.endswith('.json'): continue
            for texture in json.loads(z.read(name)).get('textures',{}).values():
                if not texture.startswith('ovigia:'): continue
                namespace,path=texture.split(':',1)
                assert f'assets/{namespace}/textures/{path}.png' in names, f'{name}: arquivo ausente: {texture}'
                assert path.startswith(('block/','item/')) or texture in registered, f'{name}: textura fora do atlas: {texture}'
                checked+=1
        assert checked>0,'Nenhuma textura própria encontrada'
        print(f'{checked} referências de textura verificadas: arquivos presentes e sprites no atlas.')

if __name__=='__main__': validate(sys.argv[1])
