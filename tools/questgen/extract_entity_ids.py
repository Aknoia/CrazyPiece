import zipfile, json, sys, re, glob, os

jars = sys.argv[1:]
out = {}
for jar in jars:
    try:
        z = zipfile.ZipFile(jar)
    except Exception as e:
        print("ERR", jar, e); continue
    for n in z.namelist():
        if re.search(r'assets/[^/]+/lang/en_us\.json$', n):
            try:
                d = json.loads(z.read(n).decode('utf-8', 'replace'))
            except Exception:
                continue
            for k, v in d.items():
                m = re.match(r'entity\.([a-z0-9_]+)\.([a-z0-9_]+)$', k)
                if m:
                    out[m.group(1) + ':' + m.group(2)] = v
for k in sorted(out):
    print(k, '=', out[k])
