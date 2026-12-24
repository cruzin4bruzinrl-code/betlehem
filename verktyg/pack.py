import re,base64,subprocess
s=open('/home/claude/quiz/index.html').read()
m=re.search(r'<script type="importmap">.*?</script>\s*<script type="module">(.*?)</script>',s,re.S)
open('scene.js','w').write(m[1])
subprocess.run(['npx','esbuild','scene.js','--bundle','--minify','--format=iife','--alias:three/addons=three/examples/jsm','--outfile=scene.out.js','--log-level=error'],check=True)
js=open('scene.out.js').read().replace('</script','<\\/script')
s=s[:m.start()]+'<script>'+js+'</script>'+s[m.end():]
css=''
for f,n,ws in(('figtree','Figtree',(400,500,600,700)),('grenze-gotisch','Grenze Gotisch',(600,))):
    for w in ws:
        b=base64.b64encode(open(f'node_modules/@fontsource/{f}/files/{f}-latin-{w}-normal.woff2','rb').read()).decode()
        css+=f"@font-face{{font-family:'{n}';font-weight:{w};src:url(data:font/woff2;base64,{b}) format('woff2')}}\n"
s,k=re.subn(r'<link rel="preconnect".*?rel="stylesheet">',lambda _:'<style>'+css+'</style>',s,flags=re.S);assert k==1
s=re.sub(r'<meta name="claude:search".*?>\n','',s)
assert 'https://cdn' not in s and 'googleapis' not in s
open('/home/claude/Vagen till Betlehem.html','w').write(s);print(len(s))
