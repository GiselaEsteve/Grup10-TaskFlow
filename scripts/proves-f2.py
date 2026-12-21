"""Proves funcionals locals. Executar només contra el TaskFlow propi."""
import os, json, urllib.request, urllib.error, http.cookiejar, uuid, datetime
BASE='http://127.0.0.1:3001/api'
PW=os.environ['TASKFLOW_DEMO_PASSWORD']
class Client:
 def __init__(self):
  self.http=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
  self.csrf=self.call('/session')[1]['csrf']
 def call(self,path,method='GET',data=None,expect=200,raw=False,ctype='application/json'):
  headers={'X-CSRF-Token':getattr(self,'csrf','')}
  if data is not None:
   headers['Content-Type']=ctype
   if not isinstance(data,bytes):data=json.dumps(data).encode()
  req=urllib.request.Request(BASE+path,data=data,headers=headers,method=method)
  try:
   with self.http.open(req,timeout=10) as r:status=r.status;body=r.read()
  except urllib.error.HTTPError as e:status=e.code;body=e.read()
  assert status==expect,(method,path,status,expect)
  print(method,path,status)
  return status,body if raw else (json.loads(body) if body else None)
 def login(self,name):
  self.call('/login','POST',{'username':name,'password':PW})
  self.csrf=self.call('/session')[1]['csrf']
admin,g,m,other=Client(),Client(),Client(),Client()
admin.call('/login','POST',{'username':'admin','password':'incorrecte-no-real'},401)
admin.login('admin');g.login('gestora');m.login('membre');other.login('membre2')
accounts=admin.call('/accounts')[1]
assert all('password_hash' not in a for a in accounts)
g.call('/accounts',expect=403)
m.call('/accounts',expect=403)
admin.call('/projects',expect=403)
member=next(a for a in accounts if a['username']=='membre')
otherid=next(a['id'] for a in accounts if a['username']=='membre2')
admin.call('/accounts/'+str(otherid),'PATCH',{'active':False})
try:other.call('/projects',expect=401)
finally:admin.call('/accounts/'+str(otherid),'PATCH',{'active':True})
other=Client();other.login('membre2')
p=g.call('/projects','POST',{'name':'Prova '+uuid.uuid4().hex[:8]},201)[1]['id']
g.call(f'/projects/{p}/members','POST',{'accountId':member['id']},201)
t=g.call(f'/projects/{p}/tasks','POST',{'title':'Tasca de prova','description':'Dades fictícies','assigneeId':member['id'],'deadline':str(datetime.date.today()+datetime.timedelta(days=7))},201)[1]['id']
m.call(f'/projects/{p}/tasks')
other.call(f'/projects/{p}/tasks',expect=403)
other.call(f'/tasks/{t}/comments',expect=403)
other.call(f'/tasks/{t}/status','PATCH',{'status':'EN_PROCES'},403)
m.call(f'/projects/{p}/members','POST',{'accountId':otherid},403)
m.call(f'/tasks/{t}/status','PATCH',{'status':'EN_PROCES'})
m.call(f'/tasks/{t}/comments','POST',{'body':'Comentari fictici'},201)
assert any(c['body']=='Comentari fictici' and c['author']=='membre' and c['created_at'] for c in g.call(f'/tasks/{t}/comments')[1])
m.call(f'/tasks/{t}/status','PATCH',{'status':'EN_REVISIO'})
m.call(f'/tasks/{t}/status','PATCH',{'status':'COMPLETADA'},403)
g.call(f'/tasks/{t}/status','PATCH',{'status':'COMPLETADA'})
assert g.call(f'/projects/{p}/tasks')[1][0]['status']=='COMPLETADA'
m.call('/logout','POST')
m.call('/projects',expect=401)
print('Proves HTTP completades')
