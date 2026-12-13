import zipfile,json,re,sys,glob
for jar in sys.argv[1:]:
    z=zipfile.ZipFile(jar); lang={}
    for n in z.namelist():
        if re.match(r'assets/[^/]+/lang/en_us\.json$',n):
            try: lang.update(json.loads(z.read(n).decode('utf-8','ignore')))
            except Exception as e: pass
    print('#####',jar.split('/')[-1])
    for n in sorted(z.namelist()):
        m=re.match(r'data/([^/]+)/advancements?/(.+)\.json$',n)
        if not m or '/recipes/' in n: continue
        try: a=json.loads(z.read(n))
        except: continue
        dsp=a.get('display')
        if not dsp: continue
        def tr(x):
            if isinstance(x,dict): return lang.get(x.get('translate'),x.get('text',x.get('translate')))
            return x
        print(f"{m.group(1)}:{m.group(2)} | {tr(dsp.get('title'))} | {tr(dsp.get('description'))}")
