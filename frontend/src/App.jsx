import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import LoginPage from "./pages/LoginPage";
import AdminHome from "./pages/AdminHome";
import AdminProductsPage from "./pages/AdminProductsPage";
import AdminDistributorsPage from "./pages/AdminDistributorsPage";
import AdminOrdersPage from "./pages/AdminOrdersPage";
import ProductsPage from "./pages/ProductsPage";
import PlaceOrderPage from "./pages/PlaceOrderPage";
import MyOrdersPage from "./pages/MyOrdersPage";
import ProtectedRoute from "./components/ProtectedRoute";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route path="/login" element={<LoginPage />} />

        <Route
          path="/products"
          element={
            <ProtectedRoute role="DISTRIBUTOR">
              <ProductsPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/place-order"
          element={
            <ProtectedRoute role="DISTRIBUTOR">
              <PlaceOrderPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/my-orders"
          element={
            <ProtectedRoute role="DISTRIBUTOR">
              <MyOrdersPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/admin"
          element={
            <ProtectedRoute role="ADMIN">
              <AdminHome />
            </ProtectedRoute>
          }
        />

        <Route
          path="/admin/products"
          element={
            <ProtectedRoute role="ADMIN">
              <AdminProductsPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/admin/distributors"
          element={
            <ProtectedRoute role="ADMIN">
              <AdminDistributorsPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/admin/orders"
          element={
            <ProtectedRoute role="ADMIN">
              <AdminOrdersPage />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;