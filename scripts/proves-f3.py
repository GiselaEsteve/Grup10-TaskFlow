"""Proves F3 exclusivament contra TaskFlow local i comptes ficticis."""
import os, json, urllib.request, urllib.error, http.cookiejar, uuid, datetime
import subprocess, pathlib, stat
BASE = 'http://127.0.0.1:3001'
PW = os.environ['TASKFLOW_DEMO_PASSWORD']
def sql(database, query):
    return subprocess.run(['docker','compose','exec','-T','db','psql','-U','postgres','-d',database,'-At','-v','ON_ERROR_STOP=1','-c',query],
                          check=True, capture_output=True, text=True).stdout.strip()

class Client:
    def __init__(self):
        self.http = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
        self.csrf = ''
        self.csrf = self.call('/session')[0]['csrf']
    def call(self,path,method='GET',data=None,expect=200,raw=False,ctype='application/json',csrf=None,root=False):
        headers={'X-CSRF-Token':self.csrf if csrf is None else csrf}
        if data is not None:
            headers['Content-Type']=ctype
            if not isinstance(data,bytes): data=json.dumps(data).encode()
        req=urllib.request.Request(BASE+('' if root else '/api')+path,data=data,headers=headers,method=method)
        try:
            with self.http.open(req,timeout=30) as r: status,body,rheaders=r.status,r.read(),r.headers
        except urllib.error.HTTPError as e: status,body,rheaders=e.code,e.read(),e.headers
        assert status==expect,(method,path,status,expect)
        if expect>=400:
            # No es mostren els cossos d'error; només comprovem que no contenen secrets.
            lower=body.lower()
            for secret in [PW,self.csrf,'clau-incorrecta-ficticia','password_hash','jdbc:postgresql','stacktrace','internal_name','integrity_tag']:
                if secret: assert secret.encode().lower() not in lower,(method,path,'dada sensible a la resposta')
            if not root:
                obj=json.loads(body)
                assert set(obj)=={'error'} and isinstance(obj['error'],str),(path,'error no genèric')
        print(method,path,status)
        return (body if raw else (json.loads(body) if body else None)),rheaders
    def login(self,name):
        self.call('/login','POST',{'username':name,'password':PW})
        self.csrf=self.call('/session')[0]['csrf']
    def upload(self,task,name,data,expect=201,csrf=None):
        boundary='TaskFlow'+uuid.uuid4().hex
        payload=(f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{name}"\r\nContent-Type: application/octet-stream\r\n\r\n').encode()+data+f'\r\n--{boundary}--\r\n'.encode()
        return self.call(f'/tasks/{task}/files','POST',payload,expect=expect,ctype=f'multipart/form-data; boundary={boundary}',csrf=csrf)[0]

baseline=int(sql('taskflow_audit','SELECT coalesce(max(id),0) FROM audit_events'))
admin,g,m,other,anon=Client(),Client(),Client(),Client(),Client()
anon.call('/login','POST',{'username':'admin','password':'clau-incorrecta-ficticia'},401)
admin.login('admin');g.login('gestora');m.login('membre');other.login('membre2')
accounts=admin.call('/accounts')[0]
assert all(set(x)=={'id','username','role','active'} for x in accounts)
member=next(x for x in accounts if x['username']=='membre')
manager=next(x for x in accounts if x['username']=='gestora')
adminid=next(x for x in accounts if x['username']=='admin')['id']
p=g.call('/projects','POST',{'name':'F3 '+uuid.uuid4().hex[:8]},201)[0]['id']
g.call(f'/projects/{p}/members','POST',{'accountId':member['id']},201)
t=g.call(f'/projects/{p}/tasks','POST',{'title':'Tasca F3','description':'Dades fictícies','assigneeId':member['id'],'deadline':str(datetime.date.today()+datetime.timedelta(days=7))},201)[0]['id']
assert any(x['id']==t for x in m.call(f'/projects/{p}/tasks')[0])
m.call(f'/tasks/{t}/status','PATCH',{'status':'EN_PROCES'})
m.call(f'/tasks/{t}/comments','POST',{'body':'Comentari F3'},201)
assert any(x['body']=='Comentari F3' and x['author']=='membre' and x['created_at'] for x in g.call(f'/tasks/{t}/comments')[0])
data=b'Document fictici TaskFlow F3\n'
doc=m.upload(t,'prova.txt',data)
fid=int(doc['id'])
assert set(doc)=={'id','original_name','size_bytes'}
listing=g.call(f'/tasks/{t}/files')[0]
assert any(x['id']==fid and x['original_name']=='prova.txt' and x['size_bytes']==len(data) for x in listing)
assert all(set(x)=={'id','original_name','size_bytes','media_type','author_id'} for x in listing)
body,h=g.call(f'/files/{fid}',raw=True)
assert body==data and h['Content-Disposition'].startswith('attachment') and h['X-Content-Type-Options']=='nosniff'
assert m.call(f'/files/{fid}',raw=True)[0]==data
internal=sql('taskflow_app',f'SELECT internal_name FROM files WHERE id={fid}')
assert str(uuid.UUID(internal))==internal
disk=pathlib.Path('storage')/internal
assert disk.is_file() and disk.read_bytes()==data and stat.S_IMODE(disk.stat().st_mode)==0o600
assert stat.S_IMODE(disk.parent.stat().st_mode)==0o700
anon.call('/storage/'+internal,expect=404,raw=True,root=True)
for c in [admin,other]:
    c.call(f'/tasks/{t}/files',expect=403)
    c.call(f'/files/{fid}',expect=403)
    c.upload(t,'prova.txt',data,403)
    c.call(f'/files/{fid}','DELETE',expect=403)
anon.call(f'/files/{fid}',expect=401)
m.upload(t,'prova.txt',data,403,csrf='token-incorrecte')
for name,content in [('prova.exe',b'no executable'),('fals.pdf',b'not a PDF'),('buit.txt',b''),('a.txt',b'\xff'),('../prova.txt',data)]:
    m.upload(t,name,content,400)
m.upload(t,'gran.txt',b'a'*(5*1024*1024+1),413)
# PDF mínim amb estructura xref vàlida: només dades fictícies.
pdf=b'%PDF-1.4\n'
offsets=[0]
for item in [b'1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n',b'2 0 obj\n<< /Type /Pages /Count 0 /Kids [] >>\nendobj\n']:
    offsets.append(len(pdf));pdf+=item
xref=len(pdf)
pdf+=b'xref\n0 3\n0000000000 65535 f \n'+b''.join(f'{x:010d} 00000 n \n'.encode() for x in offsets[1:])+f'trailer\n<< /Size 3 /Root 1 0 R >>\nstartxref\n{xref}\n%%EOF\n'.encode()
extras=[m.upload(t,'prova.pdf',pdf)['id']]
assert g.call(f'/files/{extras[0]}',raw=True)[0]==pdf
for i in range(8): extras.append(m.upload(t,f'quota{i}.txt',data)['id'])
assert len(g.call(f'/tasks/{t}/files')[0])==10
m.upload(t,'limit.txt',data,400)
# Exercim eliminacions tant de gestora com de l'autor.
for file_id in extras:
    g.call(f'/files/{file_id}','DELETE')
m.call(f'/tasks/{t}/status','PATCH',{'status':'EN_REVISIO'})
m.call(f'/tasks/{t}/status','PATCH',{'status':'COMPLETADA'},403)
g.call(f'/tasks/{t}/status','PATCH',{'status':'COMPLETADA'})
assert any(x['id']==t and x['status']=='COMPLETADA' for x in g.call(f'/projects/{p}/tasks')[0])
m.call(f'/files/{fid}','DELETE')
assert not disk.exists()
m.call(f'/files/{fid}',expect=404)
assert g.call(f'/tasks/{t}/files')[0]==[]
# Lectura audit només amb administrador PostgreSQL del laboratori, no pel compte app.
rows=sql('taskflow_audit',f"""SELECT action||'|'||result||'|'||coalesce(actor_id::text,'')||'|'||coalesce(resource_id::text,'')||'|'||request_id::text||'|'||(occurred_at IS NOT NULL)::text FROM audit_events WHERE id>{baseline} ORDER BY id""").splitlines()
events=[x.split('|') for x in rows]
assert all(len(x)==6 and x[5]=='true' and str(uuid.UUID(x[4]))==x[4] for x in events)
assert len({x[4] for x in events})==len(events)
assert any(x[:4]==['LOGIN','FAILED',str(adminid),''] for x in events)
assert sum(x[:4]==['TASK_STATUS','SUCCESS',str(member['id']),str(t)] for x in events)==2
assert any(x[:4]==['TASK_STATUS','SUCCESS',str(manager['id']),str(t)] for x in events)
assert any(x[:4]==['FILE_DELETE','SUCCESS',str(member['id']),str(fid)] for x in events)
assert any(x[:4]==['FILE_DELETE','SUCCESS',str(manager['id']),str(extras[0])] for x in events)
cols=sql('taskflow_audit',"SELECT column_name FROM information_schema.columns WHERE table_schema='public' AND table_name='audit_events' ORDER BY column_name").splitlines()
assert set(cols)=={'id','occurred_at','action','result','request_id','actor_id','resource_id'}
print('Auditoria verificada: LOGIN, TASK_STATUS, FILE_DELETE; UUID, data, actor i recurs; esquema sense secrets.')
print('Proves F3 completades; metadades, permisos, fitxers, límits i auditoria verificats.')
