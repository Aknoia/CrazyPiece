import zipfile, sys, re
for jar in sys.argv[1:]:
    z = zipfile.ZipFile(jar)
    for n in z.namelist():
        m = re.match(r'data/([^/]+)/worldgen/structure/(.+)\.json$', n)
        if m: print(m.group(1)+':'+m.group(2))
