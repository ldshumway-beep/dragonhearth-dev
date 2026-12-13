import json, hashlib, os, re, shutil, sys
OUT = '/mnt/user-data/outputs/dragonhearth-pack'
IDX = '/tmp/m14/modrinth.index.json'
CF_DIR = '/mnt/user-data/uploads/Dragonhearth/mods'
KIT = '/mnt/user-data/outputs/Dragonhearth'
VERSION = '0.1.5'

def h(path, algo):
    d = hashlib.new(algo)
    with open(path, 'rb') as f:
        for b in iter(lambda: f.read(1 << 20), b''): d.update(b)
    return d.hexdigest()

def slug(name):
    s = re.sub(r'\.(jar|zip)$', '', name.lower())
    s = re.sub(r'[^a-z0-9]+', '-', s).strip('-')
    return s

entries = []  # (dir, name, filename, side, url, sha1)
idx = json.load(open(IDX))
for f in idx['files']:
    p = f['path']
    if 'hoarfrost' in p: continue
    d, fn = os.path.split(p)
    side = 'client' if f['env']['server'] == 'unsupported' else 'both'
    entries.append((d, fn, side, f['downloads'][0], f['hashes']['sha1']))

new = [
  ('mods', 'FallingTree-1.21.1-1.21.1.11.jar', 'both', 'https://cdn.modrinth.com/data/Fb4jn8m6/versions/wxGXaJMA/FallingTree-1.21.1-1.21.1.11.jar', '7e1b3ee0ba89b556d5a468797bb1b5f4e2b8ccb7'),
  ('mods', 'BetterF3-11.0.3-NeoForge-1.21.1.jar', 'client', 'https://cdn.modrinth.com/data/8shC1gFX/versions/maXNB1dn/BetterF3-11.0.3-NeoForge-1.21.1.jar', '8fa17df26d3650416bc124be7a264bc1566a3b26'),
  ('mods', 'champions-neoforge-21.1.1.7.jar', 'both', 'https://cdn.modrinth.com/data/VJZc5cJx/versions/OQnVOM7w/champions-neoforge-21.1.1.7.jar', 'eb7a917f0b50481ece21ec49b3640c0494546bc0'),
  ('mods', 'architectury-13.0.12-neoforge.jar', 'both', 'https://cdn.modrinth.com/data/lhGA9TYQ/versions/xGfBrBzj/architectury-13.0.12-neoforge.jar', '646dace27624ac08ad8d229fe15f6601a8b7fbb2'),
  ('mods', 'SimpleBackups-1.21-4.0.21.jar', 'both', 'https://cdn.modrinth.com/data/fzSKSXVK/versions/6JQL4qSR/SimpleBackups-1.21-4.0.21.jar', '35bb3b98f330e0f6d08466860157a578a1ecfca2'),
]
entries += new

for line in open(os.path.join(KIT, 'curseforge-mods.txt'), encoding='utf-8'):
    line = line.strip()
    if not line or line.startswith('#'): continue
    name, page, fid, fn = line.split('|')
    fid = int(fid)
    url = f'https://mediafilez.forgecdn.net/files/{fid // 1000}/{fid % 1000}/{fn}'
    local = os.path.join(CF_DIR, fn)
    entries.append(('mods', fn, 'both', url, h(local, 'sha1')))

if os.path.exists(OUT): shutil.rmtree(OUT)
os.makedirs(OUT)
index_files = []
seen = set()
for d, fn, side, url, sha1 in entries:
    s = slug(fn)
    assert (d, s) not in seen, (d, s); seen.add((d, s))
    meta = os.path.join(d, s + '.pw.toml')
    os.makedirs(os.path.join(OUT, d), exist_ok=True)
    body = (f'name = "{fn}"\nfilename = "{fn}"\nside = "{side}"\n\n'
            f'[download]\nurl = "{url}"\nhash-format = "sha1"\nhash = "{sha1}"\n')
    with open(os.path.join(OUT, meta), 'w', newline='\n') as w: w.write(body)
    index_files.append((meta.replace(os.sep, '/'), True))

# pack settings (overrides)
ov = os.path.join(KIT, 'overrides')
for root, _, files in os.walk(ov):
    for fn in files:
        src = os.path.join(root, fn)
        rel = os.path.relpath(src, ov).replace(os.sep, '/')
        dst = os.path.join(OUT, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copy2(src, dst)
        index_files.append((rel, False))

index_files.sort()
lines = ['hash-format = "sha256"', '']
for rel, metafile in index_files:
    lines += ['[[files]]', f'file = "{rel}"', f'hash = "{h(os.path.join(OUT, rel), "sha256")}"']
    if metafile: lines.append('metafile = true')
    lines.append('')
with open(os.path.join(OUT, 'index.toml'), 'w', newline='\n') as w: w.write('\n'.join(lines))

pack = f'''name = "Dragonhearth"
author = "BlueLaVaa"
version = "{VERSION}"
pack-format = "packwiz:1.1.0"

[index]
file = "index.toml"
hash-format = "sha256"
hash = "{h(os.path.join(OUT, 'index.toml'), 'sha256')}"

[versions]
minecraft = "1.21.1"
neoforge = "21.1.266"
'''
with open(os.path.join(OUT, 'pack.toml'), 'w', newline='\n') as w: w.write(pack)
mods = sum(1 for r, m in index_files if m)
print('metafiles', mods, 'plain files', len(index_files) - mods)
