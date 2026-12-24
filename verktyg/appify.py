s=open('/home/claude/Vagen till Betlehem.html').read()
def r(a,b):
    global s
    assert s.count(a)==1,(s.count(a),a[:50]);s=s.replace(a,b)
r("let rot=store.get('rot',false);","let rot=false;")
r("$('#turn').hidden=!up||iw>700;","$('#turn').hidden=false;")
r("$('#turn').onclick=()=>{rot=!rot;store.set('rot',rot);layout()};","$('#turn').onclick=()=>AndroidApp.turn();")
r("window.Game={","window.atHome=()=>S.phase==='home';\nwindow.goBack=()=>{if(S.phase==='quit')A.back();else if(!$('#quit').hidden)$('#quit').click();else return false;return true};\nwindow.Game={")
r('<div id="app">','''<style>
#top{top:calc(12px + var(--ct,0px))!important;left:calc(12px + var(--cl,0px))!important;right:calc(12px + var(--cr,0px))}
.short #top{top:10px!important}
.short:not(.solo) #top{right:calc(54% + 20px + var(--cr,0px))}
#panel:not(.bare){max-height:calc(var(--H,100dvh) - 90px - var(--ct,0px))}
.short #panel:not(.bare){right:calc(12px + var(--cr,0px));max-height:calc(var(--H) - 20px)}
</style><div id="app">''')
open('/home/claude/apk/assets/index.html','w').write(s)
