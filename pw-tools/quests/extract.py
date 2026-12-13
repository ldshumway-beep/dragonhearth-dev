import zipfile,json,sys,os,re
out={}
for jar in sys.argv[2:]:
    z=zipfile.ZipFile(jar)
    items=set();ents=set();structs=set();dims=set();advs=set();names={}
    for n in z.namelist():
        m=re.match(r'assets/([^/]+)/lang/en_us\.json$',n)
        if m:
            try: d=json.loads(z.read(n).decode('utf-8','ignore'))
            except Exception: 
                try:
                    import ast; d={}
                except: d={}
            for k,v in d.items():
                p=k.split('.')
                if len(p)==3 and p[0] in('item','block'): items.add(p[1]+':'+p[2]); names[p[1]+':'+p[2]]=v
                if len(p)==3 and p[0]=='entity': ents.add(p[1]+':'+p[2]); names['E '+p[1]+':'+p[2]]=v
        m=re.match(r'data/([^/]+)/worldgen/structure/(.+)\.json$',n)
        if m: structs.add(m.group(1)+':'+m.group(2))
        m=re.match(r'data/([^/]+)/dimension/(.+)\.json$',n)
        if m: dims.add(m.group(1)+':'+m.group(2))
        m=re.match(r'data/([^/]+)/advancements?/(.+)\.json$',n)
        if m: advs.add(m.group(1)+':'+m.group(2))
        m=re.match(r'assets/([^/]+)/models/item/(.+)\.json$',n)
        if m: items.add(m.group(1)+':'+m.group(2))
    out[os.path.basename(jar)]=dict(items=sorted(items),ents=sorted(ents),structs=sorted(structs),dims=sorted(dims),advs=sorted(advs),names=names)
json.dump(out,open(sys.argv[1],'w'),indent=0)
for k,v in out.items(): print(k,{a:len(b) for a,b in v.items()})
