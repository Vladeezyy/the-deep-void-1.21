#!/usr/bin/env python3
"""26.3 -> 26.4, what only The Deep Void has (after the knowledge base's port_264.py and tools/port_26_4.py). Idempotent.
- the mod's block sounds (DeferredSoundType) become data: data/the_deep_void/block_sound_set/*.json + port/PortBlockSounds
- slots with their section, structure templates, dispensed spawn eggs, the empty food ingredient"""
import glob, json, os, re

J = 'common/src/main/java/net/sombrius/thedeepvoid/'
D = 'common/src/main/resources/data/the_deep_void/block_sound_set/'
KEYS = ('break_sound', 'step_sound', 'place_sound', 'hit_sound', 'fall_sound')


def add_import(t, name):
    line = f'import {name};\n'
    return t if line in t else re.sub(r'(?m)^(package [^\n]+\n)', lambda m: m.group(1) + '\n' + line, t, count=1)


def call_end(t, i):
    """index after the parenthesis that closes the one at t[i]"""
    depth, quoted = 0, False
    while True:
        if t[i] == '"':
            quoted = not quoted
        elif not quoted:
            depth += {'(': 1, ')': -1}.get(t[i], 0)
            if depth == 0:
                return i + 1
        i += 1


sets = {}
for f in glob.glob(D + '*.json'):
    sets[json.dumps(json.load(open(f)), sort_keys=True)] = os.path.basename(f)[:-5]


def sound_set(call, block):
    ids = re.findall(r'Identifier\.parse\("([^"]+)"\)', call)
    volume, pitch = re.match(r'new DeferredSoundType\(([\d.]+)f, ([\d.]+)f,', call).groups()
    assert len(ids) == 5, call
    # "intentionally_empty": no sound at all
    data = {k: s if ':' in s else 'minecraft:' + s for k, s in zip(KEYS, ids) if s != 'intentionally_empty'}
    if float(volume) != 1:
        data['volume'] = float(volume)
    if float(pitch) != 1:
        data['pitch'] = float(pitch)
    key = json.dumps(data, sort_keys=True)
    if key not in sets:
        name = re.sub(r'(?<!^)(?=[A-Z])', '_', re.sub(r'Block$', '', block)).lower()
        assert name not in sets.values(), name
        sets[key] = name
        os.makedirs(D, exist_ok=True)
        with open(D + name + '.json', 'w') as out:
            json.dump(data, out, indent=2)
            out.write('\n')
    return 'PortBlockSounds.' + sets[key].upper()


for f in sorted(glob.glob('common/src/main/java/**/*.java', recursive=True)):
    old = t = open(f, encoding='utf-8', newline='').read()
    base = os.path.basename(f)[:-5]
    if '/block/' in f:
        while 'new DeferredSoundType(' in t:
            i = t.index('new DeferredSoundType(')
            end = call_end(t, t.index('(', i))
            t = t[:i] + sound_set(t[i:end], base) + t[end:]
            t = add_import(t, 'net.sombrius.thedeepvoid.port.PortBlockSounds')
        if 'PortBlockSounds.' in t:
            t = re.sub(r'import [\w.]+\.DeferredSoundType;\r?\n', '', t)
            for n in ('net.minecraft.core.registries.BuiltInRegistries', 'net.minecraft.resources.Identifier'):
                if not re.search(r'(?<!\.)\b%s\.' % n.split('.')[-1], t):
                    t = t.replace(f'import {n};\n', '')
        # 26.4 has no twisting vines set: the one of 26.3 (weeping vines at pitch 0.5) is the mod's own
        if 'BlockSoundSets.TWISTING_VINES' in t:
            t = add_import(t.replace('BlockSoundSets.TWISTING_VINES', 'PortBlockSounds.TWISTING_VINES'), 'net.sombrius.thedeepvoid.port.PortBlockSounds')
        t = re.sub(r'BlockSoundSets\.AMETHYST\b', 'BlockSoundSets.AMETHYST_BLOCK', t)
        t = t.replace('.sound(BlockSoundSets.EMPTY)', '.noSound()')
        if not re.search(r'BlockSoundSets\.[A-Z]', t):
            t = t.replace('import net.minecraft.world.level.block.sounds.BlockSoundSets;\n', '')
        t = t.replace('BlockSetType.OAK', 'BlockSetType.DEFAULT_WOOD')
    if '/inventory/' in f:
        t = re.sub(r'new Slot\((inv, sj \+ \(si \+ 1\) \* 9, (?:(?!Section).)*?)\)\);', r'new Slot(\1, Slot.Section.INVENTORY));', t)
        t = re.sub(r'new Slot\((inv, si, (?:(?!Section).)*?)\)\);', r'new Slot(\1, Slot.Section.HOTBAR));', t)
    t = re.sub(r'(getStructureTemplateManager\(\)|structureManager)\.getOrCreate\(', r'\1.getOrEmpty(', t)
    t = t.replace('return Ingredient.of().test(stack);', 'return false;')
    if 'return false;' in t and 'Ingredient.' not in t.replace('crafting.Ingredient;', ''):
        t = t.replace('import net.minecraft.world.item.crafting.Ingredient;\n', '')
    if t != old:
        open(f, 'w', encoding='utf-8', newline='').write(t)

TWISTING = {k: 'minecraft:block.weeping_vines.' + k[:-6] for k in KEYS} | {'pitch': 0.5}
with open(D + 'twisting_vines.json', 'w') as out:
    json.dump(TWISTING, out, indent=2)
    out.write('\n')
names = sorted(os.path.basename(f)[:-5] for f in glob.glob(D + '*.json'))
with open(J + 'port/PortBlockSounds.java', 'w') as out:
    out.write('''package net.sombrius.thedeepvoid.port;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

import net.sombrius.thedeepvoid.TheDeepVoidMod;

/** The mod's block sounds. 26.4: a sound set is data (data/the_deep_void/block_sound_set), a block has its key */
public final class PortBlockSounds {
''' + ''.join(f'\tpublic static final ResourceKey<BlockSoundSet> {n.upper()} = key("{n}");\n' for n in names) + '''
	private PortBlockSounds() {
	}

	private static ResourceKey<BlockSoundSet> key(String name) {
		return ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(TheDeepVoidMod.MODID, name));
	}
}
''')
print(len(names), 'block sound sets')


# --- data
def write(f, d):
    with open(f, 'w') as out:
        json.dump(d, out, indent=2, ensure_ascii=False)
        out.write('\n')


def upscale(o):
    """minecraft:interpolated is minecraft:upscale with a cell for each axis"""
    if isinstance(o, list):
        return [upscale(x) for x in o]
    if not isinstance(o, dict):
        return o
    o = {k: upscale(v) for k, v in o.items()}
    if o.get('type') == 'minecraft:interpolated':
        axis = lambda n: {'cell_size': n, 'mode': 'interpolate_linear'}
        return {'type': 'minecraft:upscale', 'input': o['input'], 'x': axis(o['cell_size_xz']), 'y': axis(o['cell_size_y']), 'z': axis(o['cell_size_xz'])}
    return o


DATA = 'common/src/main/resources/data/the_deep_void/'
for name in ('deep_void', 'the_pit'):
    f = DATA + f'dimension/{name}.json'
    d = json.load(open(f))
    settings = d['generator']['settings']
    # the default block is the last rule of the material rule now (without it: air)
    block = settings.pop('default_block', None)
    d['generator']['settings'] = upscale(settings)
    # vanilla's multi_noise refuses overlapping climate ranges now: port/PortBiomeSource
    if len(d['generator']['biome_source'].get('biomes', [])) > 1:
        d['generator']['biome_source']['type'] = 'the_deep_void:overlapping_multi_noise'
    write(f, d)
    if block is not None:
        f = DATA + f'{settings["material_rule"].replace("the_deep_void:", "worldgen/material_rule/")}.json'
        rule = json.load(open(f))
        assert rule['type'] == 'minecraft:sequence'
        rule['sequence'].append({'type': 'minecraft:block', 'result_state': block})
        write(f, rule)
    # the dark disc under the horizon is an attribute now
    f = DATA + f'dimension_type/{name}.json'
    d = json.load(open(f))
    d['attributes']['minecraft:visual/has_sky_occluder'] = True
    write(f, d)

f = 'common/src/main/resources/data/minecraft/tags/fluid/'
write(f + 'swimmable.json', json.load(open(f + 'water.json')))
