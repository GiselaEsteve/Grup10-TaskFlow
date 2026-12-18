import React, {useEffect, useState} from 'react';
import {createRoot} from 'react-dom/client';
import './style.css';

function App() {
  const [data,setData] = useState(null);
  const [error,setError] = useState('');
  useEffect(() => {
    fetch('/api/demo')
      .then(r => { if (!r.ok) throw new Error('HTTP '+r.status); return r.json(); })
      .then(setData)
      .catch(() => setError('No s’ha pogut connectar amb l’API.'));
  },[]);
  return <main style={{maxWidth:640,margin:'60px auto',padding:24}}>
    <div className="brand"><span className="mark">T</span>TaskFlow</div>
    <h1 style={{marginTop:24}}>Circuit React – API – SQL</h1>
    <p>Registre fictici recuperat de taskflow_app mitjançant Spring Boot.</p>
    <section style={{background:'white',padding:24,borderRadius:12,marginTop:20}}>
      {error ? <p role="alert">{error}</p> : data ? <><h2>Usuari de prova</h2><p>{data.username}</p></> : <p>Carregant...</p>}
    </section>
  </main>;
}
createRoot(document.getElementById('root')).render(<App/>);
