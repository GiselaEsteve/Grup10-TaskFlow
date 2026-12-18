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
async function session(){const s=await api('/session');csrf=s.csrf;return s.user;}
function App(){
 const [user,setUser]=useState(null),[ready,setReady]=useState(false),[error,setError]=useState(''),[notice,setNotice]=useState('');
 const [accounts,setAccounts]=useState([]);
 const [busy,setBusy]=useState(false);
 function clear(){setError('');setNotice('');}
 async function run(fn,ok){clear();setBusy(true);try{await fn();if(ok)setNotice(ok);}catch(e){setError(e.message);}finally{setBusy(false);}}
 async function load(u){if(u.role==='ADMIN'){setAccounts(await api('/accounts'));return;}}
 useEffect(()=>{session().then(async u=>{setUser(u);if(u)await load(u);}).catch(e=>setError(e.message)).finally(()=>setReady(true));},[]);
 function form(e,fn,ok){e.preventDefault();const el=e.currentTarget,values=new FormData(el);run(async()=>{await fn(values);el.reset();},ok);}
 async function login(e){form(e,async f=>{await api('/login','POST',{username:f.get('username'),password:f.get('password')});const u=await session();setUser(u);await load(u);});}
 function logout(){run(async()=>{await api('/logout','POST');setUser(null);setAccounts([]);await session();});}
 if(!ready)return <main className="loading">Carregant TaskFlow…</main>;
 if(!user)return <div className="login-page"><section className="login-card"><div className="brand"><span className="mark">T</span> TaskFlow</div><h1>Inicia sessió</h1><p>Accedeix als teus projectes i tasques.</p>{error&&<div role="alert" className="error">{error}</div>}<form onSubmit={login}><label>Usuari<input name="username" required autoComplete="username"/></label><label>Contrasenya<input name="password" type="password" required autoComplete="current-password"/></label><button disabled={busy}>Entrar</button></form></section></div>;
 return <div className="shell"><aside><div className="brand"><span className="mark">T</span> TaskFlow</div><div className="profile"><b>{user.username}</b><small>{roles[user.role]}</small></div><nav><button className="nav-active" >{user.role==='ADMIN'?'Comptes':'Projectes'}</button></nav><button className="logout" onClick={logout}>Tancar sessió</button></aside><main><header><div><div className="eyebrow">{roles[user.role]}</div><h1>{user.role==='ADMIN'?'Administració de comptes':'Els meus projectes'}</h1></div><span className="avatar">{user.username[0].toUpperCase()}</span></header>{error&&<div role="alert" className="error">{error}</div>}{notice&&<div role="status" className="notice">{notice}</div>}
 {user.role==='ADMIN'?<section className="panel"><h2>Comptes</h2><table><thead><tr><th>Usuari</th><th>Perfil</th><th>Estat</th><th>Acció</th></tr></thead><tbody>{accounts.map(a=><tr key={a.id}><td>{a.username}</td><td>{roles[a.role]}</td><td><span className={'pill '+(a.active?'green':'muted')}>{a.active?'Actiu':'Inactiu'}</span></td><td>{a.id!==user.id&&<button className="small secondary" disabled={busy} onClick={()=>run(async()=>{await api('/accounts/'+a.id,'PATCH',{active:!a.active});await load(user);},'Compte actualitzat')}>{a.active?'Desactivar':'Activar'}</button>}</td></tr>)}</tbody></table></section>
 :<section className="panel"><h2>Perfil autenticat</h2><p>La gestió de projectes s’incorporarà a la següent integració.</p></section>}
 </main></div>;
}
createRoot(document.getElementById('root')).render(<App/>);
