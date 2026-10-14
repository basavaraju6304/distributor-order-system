import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import LoginPage from "./pages/LoginPage";
import { useAuth } from "./context/AuthContext";

function TempHome(props) {
  const { auth, logout } = useAuth();

  if (auth === null) {
    return <Navigate to="/login" replace />;
  }

  return (
    <div className="page">
      <h2>{props.title}</h2>
      <p>
        Logged in as <b>{auth.username}</b> ({auth.role})
      </p>
      <button onClick={logout}>Logout</button>
    </div>
  );
}

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/products" element={<TempHome title="Distributor home" />} />
        <Route path="/admin" element={<TempHome title="Admin home" />} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;