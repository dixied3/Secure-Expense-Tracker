import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'
import { AuthProvider } from './context/AuthContext.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    {/* Now the entire application can access authentication state. */}
    <AuthProvider>
      <App />
    </AuthProvider>
  </StrictMode>,
)
