import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const role = await login(username, password);
      if (role === "ADMIN") {
        navigate("/admin");
      } else {
        navigate("/products");
      }
    } catch (err) {
      if (err.response) {
        setError(err.response.data.message || "Login failed");
      } else {
        setError("Cannot reach the server. Is the backend running?");
      }
      setLoading(false);
    }
  };

  let buttonText = "Login";
  if (loading) {
    buttonText = "Signing in...";
  }

  return (
    <div className="login-wrapper">
      <form className="login-card" onSubmit={handleSubmit} autoComplete="off">
        <h2>Order Management</h2>

        {error && <div className="error">{error}</div>}

        <div className="field">
          <label htmlFor="username">Username</label>
          <input
            id="username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            autoComplete="off"
            required
          />
        </div>

        <div className="field">
          <label htmlFor="password">Password</label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            autoComplete="new-password"
            required
          />
        </div>

        <button className="btn" type="submit" disabled={loading}>
          {buttonText}
        </button>
      </form>
    </div>
  );
}

export default LoginPage;