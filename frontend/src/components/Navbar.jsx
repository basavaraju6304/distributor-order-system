import { useAuth } from "../context/AuthContext";

function Navbar() {
  const { auth, logout } = useAuth();

  if (auth === null) {
    return null;
  }

  return (
    <div className="navbar">
      <h3>Order Management</h3>
      <div className="navbar-right">
        <span>
          {auth.username} ({auth.role})
        </span>
        <button onClick={logout}>Logout</button>
      </div>
    </div>
  );
}

export default Navbar;