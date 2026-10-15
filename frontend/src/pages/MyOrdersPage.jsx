import { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import Navbar from "../components/Navbar";

function MyOrdersPage() {
  const [orders, setOrders] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [status, setStatus] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [selectedOrder, setSelectedOrder] = useState(null);

  // Load the list of orders when the page opens, or when page/status changes
  useEffect(() => {
    const loadOrders = async () => {
      const params = { page: page, size: 3 };
      if (status !== "") {
        params.status = status;
      }

      try {
        const res = await axiosClient.get("/orders/my", { params: params });
        setOrders(res.data.content);
        setTotalPages(res.data.totalPages);
        setError("");
      } catch (err) {
        console.log(err);
        setError("Could not load orders. Please try again.");
      }
      setLoading(false);
    };

    loadOrders();
  }, [page, status]);

  // Called when the user picks a status in the dropdown
  const handleStatusChange = (e) => {
    setStatus(e.target.value);
    setPage(0);
    setSelectedOrder(null);
  };

  // Called when the user clicks View on one row
  const handleView = async (orderId) => {
    try {
      const res = await axiosClient.get("/orders/my/" + orderId);
      setSelectedOrder(res.data);
      setError("");
    } catch (err) {
      console.log(err);
      setError("Could not load order details.");
    }
  };

  // Turns 2026-10-13T15:30:00.123 into 2026-10-13 15:30
  const formatDate = (text) => {
    return text.replace("T", " ").substring(0, 16);
  };

  return (
    <div>
      <Navbar />
      <div className="page">
        <h2>My Orders</h2>

        <div className="toolbar">
          <select value={status} onChange={handleStatusChange}>
            <option value="">All statuses</option>
            <option value="PENDING">Pending</option>
            <option value="CONFIRMED">Confirmed</option>
            <option value="SHIPPED">Shipped</option>
            <option value="DELIVERED">Delivered</option>
          </select>
        </div>

        {error && <div className="error">{error}</div>}
        {loading && <p>Loading...</p>}
        {!loading && orders.length === 0 && <p>No orders found.</p>}

        {orders.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Order no.</th>
                <th>Date</th>
                <th>Status</th>
                <th>Total</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {orders.map((order) => (
                <tr key={order.id}>
                  <td>{order.id}</td>
                  <td>{formatDate(order.createdAt)}</td>
                  <td>
                    <span className={"badge " + order.status}>
                      {order.status}
                    </span>
                  </td>
                  <td>₹{order.totalAmount}</td>
                  <td>
                    <button
                      className="view-btn"
                      onClick={() => handleView(order.id)}
                    >
                      View
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        <div className="pager">
          <button disabled={page === 0} onClick={() => setPage(page - 1)}>
            Previous
          </button>
          <span>
            Page {page + 1} of {totalPages}
          </span>
          <button
            disabled={page + 1 >= totalPages}
            onClick={() => setPage(page + 1)}
          >
            Next
          </button>
        </div>

        {selectedOrder !== null && (
          <div className="detail-card">
            <h3>Order no. {selectedOrder.id}</h3>
            <p>
              Status:{" "}
              <span className={"badge " + selectedOrder.status}>
                {selectedOrder.status}
              </span>
            </p>
            <p>Date: {formatDate(selectedOrder.createdAt)}</p>

            <table className="table">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Quantity</th>
                  <th>Unit price</th>
                  <th>Line total</th>
                </tr>
              </thead>
              <tbody>
                {selectedOrder.items.map((item) => (
                  <tr key={item.productId}>
                    <td>{item.productName}</td>
                    <td>{item.quantity}</td>
                    <td>₹{item.unitPrice}</td>
                    <td>₹{item.lineTotal}</td>
                  </tr>
                ))}
              </tbody>
            </table>

            <p>
              <b>Total: ₹{selectedOrder.totalAmount}</b>
            </p>
            <button className="view-btn" onClick={() => setSelectedOrder(null)}>
              Close
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export default MyOrdersPage;