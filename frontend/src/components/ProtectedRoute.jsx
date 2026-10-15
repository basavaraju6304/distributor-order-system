import { Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function ProtectedRoute(props) {
  const { auth } = useAuth();

  // Case 1: nobody is logged in
  if (auth === null) {
    return <Navigate to="/login" replace />;
  }

  // Case 2: logged in, but this page is for a different role
  if (props.role && auth.role !== props.role) {
    if (auth.role === "ADMIN") {
      return <Navigate to="/admin" replace />;
    } else {
      return <Navigate to="/products" replace />;
    }
  }

  // Case 3: everything is fine, show the page
  return props.children;
}

export default ProtectedRoute;