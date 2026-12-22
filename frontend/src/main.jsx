import React,{useEffect,useState} from 'react';
import {createRoot} from 'react-dom/client';
import './style.css';

const states={PENDENT:'Pendent',EN_PROCES:'En procés',EN_REVISIO:'En revisió',COMPLETADA:'Completada'};
const roles={ADMIN:'Administradora',MANAGER:'Gestora',MEMBER:'Membre'};
let csrf='';
async function api(path,method='GET',body){
 const headers={};if(method!=='GET')headers['X-CSRF-Token']=csrf;
 if(body!==undefined&&!(body instanceof FormData)){headers['Content-Type']='application/json';body=JSON.stringify(body);}
 const response=await fetch('/api'+path,{method,headers,body,credentials:'same-origin'});
 const payload=await response.text();let data=null;
 if(payload){try{data=JSON.parse(payload);}catch{data=null;}}
 if(!response.ok)throw Error(data?.error||('Error '+response.status));
 return data;
}
async function downloadDocument(file){
 const response=await fetch('/api/files/'+file.id,{credentials:'same-origin',cache:'no-store'});
 if(!response.ok){
  const payload=await response.json().catch(()=>null);
  throw Error(payload?.error||('Error '+response.status));
 }
 const blob=await response.blob(),url=URL.createObjectURL(blob);
 const link=document.createElement('a');link.href=url;link.download=file.original_name;
 document.body.appendChild(link);
 try{link.click();}finally{link.remove();setTimeout(()=>URL.revokeObjectURL(url),1000);}
}
async function session(){const s=await api('/session');csrf=s.csrf;return s.user;}
function App(){
 const [user,setUser]=useState(null),[ready,setReady]=useState(false),[error,setError]=useState(''),[notice,setNotice]=useState('');
 const [accounts,setAccounts]=useState([]),[projects,setProjects]=useState([]),[members,setMembers]=useState([]),[projectMembers,setProjectMembers]=useState([]),[project,setProject]=useState(null),[tasks,setTasks]=useState([]),[selected,setSelected]=useState(null),[comments,setComments]=useState([]),[files,setFiles]=useState([]);
 const [busy,setBusy]=useState(false);
 const task=tasks.find(t=>t.id===selected);
 function clear(){setError('');setNotice('');}
 async function run(fn,ok){clear();setBusy(true);try{await fn();if(ok)setNotice(ok);}catch(e){setError(e.message);}finally{setBusy(false);}}
 async function load(u){if(u.role==='ADMIN'){setAccounts(await api('/accounts'));return;}setProjects(await api('/projects'));if(u.role==='MANAGER')setMembers(await api('/members'));}
 async function showProject(p){setProject(p);setSelected(null);setComments([]);setFiles([]);setTasks(await api('/projects/'+p.id+'/tasks'));if(user.role==='MANAGER')setProjectMembers(await api('/projects/'+p.id+'/members'));}
 async function showTask(t){setSelected(t.id);setComments(await api('/tasks/'+t.id+'/comments'));setFiles(await api('/tasks/'+t.id+'/files'));}
 async function updateTasks(){setTasks(await api('/projects/'+project.id+'/tasks'));}
 useEffect(()=>{session().then(async u=>{setUser(u);if(u)await load(u);}).catch(e=>setError(e.message)).finally(()=>setReady(true));},[]);
 function form(e,fn,ok){e.preventDefault();const el=e.currentTarget,values=new FormData(el);run(async()=>{await fn(values);el.reset();},ok);}
 async function login(e){form(e,async f=>{await api('/login','POST',{username:f.get('username'),password:f.get('password')});const u=await session();setUser(u);await load(u);});}
 function logout(){run(async()=>{await api('/logout','POST');setUser(null);setProject(null);setSelected(null);setProjects([]);setTasks([]);setAccounts([]);setFiles([]);setComments([]);await session();});}
 const next=task?user.role==='MEMBER'&&task.assignee_id===user.id?(task.status==='PENDENT'?['EN_PROCES']:task.status==='EN_PROCES'?['EN_REVISIO']:[]):user.role==='MANAGER'&&task.status==='EN_REVISIO'?['COMPLETADA','EN_PROCES']:[]:[];
 if(!ready)return <main className="loading">Carregant TaskFlow…</main>;
 if(!user)return <div className="login-page"><section className="login-card"><div className="brand"><span className="mark">T</span> TaskFlow</div><h1>Inicia sessió</h1><p>Accedeix als teus projectes i tasques.</p>{error&&<div role="alert" className="error">{error}</div>}<form onSubmit={login}><label>Usuari<input name="username" required autoComplete="username"/></label><label>Contrasenya<input name="password" type="password" required autoComplete="current-password"/></label><button disabled={busy}>Entrar</button></form></section></div>;
 return <div className="shell"><aside><div className="brand"><span className="mark">T</span> TaskFlow</div><div className="profile"><b>{user.username}</b><small>{roles[user.role]}</small></div><nav><button className="nav-active" onClick={()=>{setProject(null);setSelected(null);}}>{user.role==='ADMIN'?'Comptes':'Projectes'}</button>{projects.map(p=><button key={p.id} className={p.id===project?.id?'nav-active':''} onClick={()=>run(()=>showProject(p))}>{p.name}</button>)}</nav><button className="logout" onClick={logout}>Tancar sessió</button></aside><main><header><div><div className="eyebrow">{roles[user.role]}</div><h1>{user.role==='ADMIN'?'Administració de comptes':project?.name||'Els meus projectes'}</h1></div><span className="avatar">{user.username[0].toUpperCase()}</span></header>{error&&<div role="alert" className="error">{error}</div>}{notice&&<div role="status" className="notice">{notice}</div>}
 {user.role==='ADMIN'?<section className="panel"><h2>Comptes</h2><table><thead><tr><th>Usuari</th><th>Perfil</th><th>Estat</th><th>Acció</th></tr></thead><tbody>{accounts.map(a=><tr key={a.id}><td>{a.username}</td><td>{roles[a.role]}</td><td><span className={'pill '+(a.active?'green':'muted')}>{a.active?'Actiu':'Inactiu'}</span></td><td>{a.id!==user.id&&<button className="small secondary" disabled={busy} onClick={()=>run(async()=>{await api('/accounts/'+a.id,'PATCH',{active:!a.active});await load(user);},'Compte actualitzat')}>{a.active?'Desactivar':'Activar'}</button>}</td></tr>)}</tbody></table></section>
 :!project?<><div className="section-title"><h2>Projectes</h2></div>{user.role==='MANAGER'&&<section className="panel"><h3>Nou projecte</h3><form className="inline" onSubmit={e=>form(e,async f=>{await api('/projects','POST',{name:f.get('name')});await load(user);},'Projecte creat')}><input name="name" aria-label="Nom del projecte" placeholder="Nom del projecte" required maxLength={150}/><button disabled={busy}>Crear projecte</button></form></section>}<div className="project-grid">{projects.map(p=><button className="project-card" key={p.id} onClick={()=>run(()=>showProject(p))}><span className="folder-icon">▤</span><strong>{p.name}</strong><span>Obrir projecte →</span></button>)}</div>{!projects.length&&<p className="empty">Encara no tens projectes.</p>}</>
 :<><button className="back" onClick={()=>{setProject(null);setSelected(null);}}>← Tots els projectes</button>{user.role==='MANAGER'&&<div className="two"><section className="panel"><h3>Membres</h3><div className="chips">{projectMembers.map(m=><span className="pill" key={m.id}>{m.username}</span>)}</div><form onSubmit={e=>form(e,async f=>{await api('/projects/'+project.id+'/members','POST',{accountId:Number(f.get('accountId'))});setProjectMembers(await api('/projects/'+project.id+'/members'));},'Membre incorporat')}><label>Afegir membre<select name="accountId" required><option value="">Selecciona un membre</option>{members.filter(m=>!projectMembers.some(x=>x.id===m.id)).map(m=><option key={m.id} value={m.id}>{m.username}</option>)}</select></label><button disabled={busy}>Afegir</button></form></section><section className="panel"><h3>Nova tasca</h3><form onSubmit={e=>form(e,async f=>{await api('/projects/'+project.id+'/tasks','POST',{title:f.get('title'),description:f.get('description'),assigneeId:Number(f.get('assigneeId')),deadline:f.get('deadline')});await updateTasks();},'Tasca creada')}><label>Títol<input name="title" required maxLength={160}/></label><label>Descripció<textarea name="description" required maxLength={4000}/></label><div className="two"><label>Responsable<select name="assigneeId" required><option value="">Selecciona</option>{projectMembers.map(m=><option key={m.id} value={m.id}>{m.username}</option>)}</select></label><label>Data límit<input name="deadline" type="date" required/></label></div><button disabled={busy}>Crear tasca</button></form></section></div>}
 <section className="panel"><h2>Tasques <span className="count">{tasks.length}</span></h2>{!tasks.length?<p className="empty">No hi ha tasques en aquest projecte.</p>:<div className="task-list">{tasks.map(t=><button className={'task-row '+(t.id===selected?'selected':'')} key={t.id} onClick={()=>run(()=>showTask(t))}><span><strong>{t.title}</strong><small>{t.assignee} · {String(t.deadline).slice(0,10)}</small></span><span className={'pill '+t.status.toLowerCase()}>{states[t.status]}</span></button>)}</div>}</section>
 {task&&<section className="panel detail"><h2>{task.title}</h2><p>{task.description}</p><div className="actions">{next.map(s=><button key={s} disabled={busy} onClick={()=>run(async()=>{await api('/tasks/'+task.id+'/status','PATCH',{status:s});await updateTasks();},'Estat actualitzat')}>{s==='EN_PROCES'&&task.status==='EN_REVISIO'?'Retornar a En procés':'Passar a '+states[s]}</button>)}</div><div className="two"><div><h3>Comentaris</h3>{comments.map(c=><article className="comment" key={c.id}><b>{c.author}</b><small>{new Date(c.created_at).toLocaleString('ca')}</small><p>{c.body}</p></article>)}<form onSubmit={e=>form(e,async f=>{await api('/tasks/'+task.id+'/comments','POST',{body:f.get('body')});setComments(await api('/tasks/'+task.id+'/comments'));},'Comentari desat')}><textarea name="body" aria-label="Comentari" placeholder="Escriu un comentari…" required maxLength={2000}/><button disabled={busy}>Publicar</button></form></div><div><h3>Documents</h3>{files.map(f=><div className="file" key={f.id}><a href={'/api/files/'+f.id} download={f.original_name} onClick={e=>{e.preventDefault();if(!busy)run(()=>downloadDocument(f));}}>{f.original_name}</a><small>{Math.ceil(f.size_bytes/1024)} KB</small>{(user.role==='MANAGER'||user.id===f.author_id)&&<button className="small secondary" disabled={busy} onClick={()=>{if(confirm('Eliminar el document?'))run(async()=>{await api('/files/'+f.id,'DELETE');setFiles(await api('/tasks/'+task.id+'/files'));},'Document eliminat');}}>Eliminar</button>}</div>)}<form onSubmit={e=>form(e,async f=>{await api('/tasks/'+task.id+'/files','POST',f);setFiles(await api('/tasks/'+task.id+'/files'));},'Document pujat')}><label>Adjunta un document PDF o TXT (màxim 5 MB, 10 documents per tasca)<input type="file" name="file" accept=".pdf,.txt" required/></label><button disabled={busy}>Pujar document</button></form></div></div></section>}</>}
 </main></div>;
}
createRoot(document.getElementById('root')).render(<App/>);
