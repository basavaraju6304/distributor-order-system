import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function Navbar() {
  const { auth, logout } = useAuth();

  if (auth === null) {
    return null;
  }

  const isDistributor = auth.role === "DISTRIBUTOR";
  const isAdmin = auth.role === "ADMIN";

  return (
    <div className="navbar">
      <div className="navbar-left">
        <h3>Order Management</h3>

        {isDistributor && <Link to="/products">Products</Link>}
        {isDistributor && <Link to="/place-order">Place Order</Link>}
        {isDistributor && <Link to="/my-orders">My Orders</Link>}

        {isAdmin && <Link to="/admin">Home</Link>}
        {isAdmin && <Link to="/admin/products">Products</Link>}
        {isAdmin && <Link to="/admin/distributors">Distributors</Link>}
        {isAdmin && <Link to="/admin/orders">Orders</Link>}
      </div>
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