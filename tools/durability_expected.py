"""Issue #8: the max damage of every item of the original (Forge 1.20.1 source, 0 = not damageable), sorted, for
tools/durability-expected.txt (tools/servertest.sh compares the server's durability.txt with it).
Usage: python3 tools/durability_expected.py <TheDeepVoid 1.20.1 checkout> > tools/durability-expected.txt"""
import re, pathlib, sys
O = pathlib.Path(sys.argv[1]) / 'src/main/java/net/sombrius/thedeepvoid'
BASE = {'HELMET': 11, 'CHESTPLATE': 16, 'LEGGINGS': 15, 'BOOTS': 13}
INNER = {'Helmet': 'HELMET', 'Chestplate': 'CHESTPLATE', 'Leggings': 'LEGGINGS', 'Boots': 'BOOTS'}
items = (O / 'init/TheDeepVoidModItems.java').read_text()
out = {}
for m in re.finditer(r'REGISTRY\.register\("(\w+)",\s*\(\) -> new (\w+)(?:\.(\w+))?\(([^;]*)\);', items):
    rid, cls, inner, args = m.groups()
    f = O / 'item' / f'{cls}.java'
    src = f.read_text() if f.exists() else ''
    # explicit durability in the item's own properties (registration line or the class / inner class constructor)
    body = src
    if inner:
        im = re.search(r'class ' + inner + r'\b.*?\n\t\}', src, re.S)
        body = im.group(0) if im else src
    explicit = re.search(r'\.durability\((\d+)\)', args) or re.search(r'\.durability\((\d+)\)', body)
    val = 0
    if explicit:
        val = int(explicit.group(1))
    else:
        arm = re.search(r'getDurabilityForType\(ArmorItem\.Type type\) \{\s*return new int\[\]\{13, 15, 16, 11\}\[type\.getSlot\(\)\.getIndex\(\)\] \* (\d+);', src)
        uses = re.search(r'public int getUses\(\) \{\s*return (\d+);', src)
        dd = re.search(r'\.defaultDurability\((\d+)\)', src)
        if arm:
            t = INNER.get(inner) or (re.search(r'ArmorItem\.Type\.(\w+)', args) or [None, None])[1]
            val = BASE[t] * int(arm.group(1)) if t else -1
        elif uses:
            val = int(uses.group(1))
        elif dd:
            val = int(dd.group(1))
    out[rid] = val
for k in sorted(out):
    print(k, out[k])
