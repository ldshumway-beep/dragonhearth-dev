"""Rebuild index.toml + pack.toml hash for the packwiz repo. Usage: reindex.py REPO VERSION"""
import hashlib, os, sys, re
R, VER = sys.argv[1], sys.argv[2]
PRESERVE = {'servers.dat', 'config/iris.properties', 'config/xaero/minimap/profiles/default.cfg', 'config/xaero/world-map/profiles/default.cfg'}
SKIP = {'pack.toml', 'index.toml', 'README.md', '.gitattributes'}
sha = lambda p: hashlib.sha256(open(p, 'rb').read()).hexdigest()
files = []
for root, dirs, fs in os.walk(R):
    dirs[:] = [d for d in dirs if d != '.git']
    for f in fs:
        rel = os.path.relpath(os.path.join(root, f), R).replace(os.sep, '/')
        if rel not in SKIP: files.append(rel)
out = ['hash-format = "sha256"', '']
for rel in sorted(files):
    out += ['[[files]]', f'file = "{rel}"', f'hash = "{sha(os.path.join(R, rel))}"']
    if rel.endswith('.pw.toml'): out.append('metafile = true')
    if rel in PRESERVE: out.append('preserve = true')
    out.append('')
open(os.path.join(R, 'index.toml'), 'w', newline='\n').write('\n'.join(out))
p = open(os.path.join(R, 'pack.toml')).read()
p = re.sub(r'(?m)^version = ".*"$', f'version = "{VER}"', p)
p = re.sub(r'(\[index\][^\[]*?hash = ")[0-9a-f]+(")', lambda m: m.group(1) + sha(os.path.join(R, 'index.toml')) + m.group(2), p, flags=re.S)
open(os.path.join(R, 'pack.toml'), 'w', newline='\n').write(p)
print(len(files), 'files indexed; version', VER)
