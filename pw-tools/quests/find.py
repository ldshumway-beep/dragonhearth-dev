import json,sys,re
d={}
for f in ('/tmp/ids/ids.json','/tmp/ids/ids2.json'):
    for k,v in json.load(open(f)).items(): d[k]=v
pat=re.compile(sys.argv[1])
kind=sys.argv[2] if len(sys.argv)>2 else 'items'
for jar,v in d.items():
    hits=[i for i in v[kind] if pat.search(i)]
    if hits: print(jar[:25],hits[:60])
