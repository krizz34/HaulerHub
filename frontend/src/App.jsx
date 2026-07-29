import { useState } from 'react';
import GuestView from './pages/GuestView';
import OperatorView from './pages/OperatorView';

function App() {
  const [role, setRole] = useState('guest');

  return (
    <div className="app">
      <header className="app-header">
        <div>
          <h1>HaulerHub</h1>
          <p className="subtitle">Parking discovery and booking for heavy vehicles</p>
        </div>
        <div className="role-switch" role="group" aria-label="View switch">
          <button
            type="button"
            className={role === 'guest' ? 'active' : ''}
            onClick={() => setRole('guest')}
          >
            Guest Driver
          </button>
          <button
            type="button"
            className={role === 'operator' ? 'active' : ''}
            onClick={() => setRole('operator')}
          >
            Operator
          </button>
        </div>
      </header>

      <main className="app-main">
        {role === 'guest' ? <GuestView /> : <OperatorView />}
      </main>
    </div>
  );
}

export default App;
