import { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import Navbar from "../components/Navbar";

function AdminOrdersPage() {
  // Table data
  const [orders, setOrders] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [statusFilter, setStatusFilter] = useState("");
  const [reloadCount, setReloadCount] = useState(0);
  const [loading, setLoading] = useState(true);

  // Detail data
  const [selectedOrder, setSelectedOrder] = useState(null);

  // Messages
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  // Load the table when the page opens, or when page/filter/reloadCount changes
  useEffect(() => {
    const loadOrders = async () => {
      const params = { page: page, size: 5 };
      if (statusFilter !== "") {
        params.status = statusFilter;
      }

      try {
        const res = await axiosClient.get("/orders", { params: params });
        setOrders(res.data.content);
        setTotalPages(res.data.totalPages);
      } catch (err) {
        console.log(err);
        setError("Could not load orders. Please try again.");
      }
      setLoading(false);
    };

    loadOrders();
  }, [page, statusFilter, reloadCount]);

  // Shows the backend's error message in the red box
  const showError = (err) => {
    if (err.response) {
      setError(err.response.data.message || "Something went wrong");
    } else {
      setError("Cannot reach the server. Is the backend running?");
    }
  };

  const handleFilterChange = (e) => {
    setStatusFilter(e.target.value);
    setPage(0);
    setSelectedOrder(null);
  };

  // Load one order with its items
  const viewOrder = async (orderId) => {
    setError("");
    try {
      const res = await axiosClient.get("/orders/" + orderId);
      setSelectedOrder(res.data);
    } catch (err) {
      console.log(err);
      showError(err);
    }
  };

  // Change the status of the selected order
  const changeStatus = async (newStatus) => {
    setError("");
    setSuccess("");
    try {
      await axiosClient.put("/orders/" + selectedOrder.id + "/status", {
        status: newStatus,
      });
      setSuccess("Order " + selectedOrder.id + " is now " + newStatus + ".");
      await viewOrder(selectedOrder.id);
      setReloadCount(reloadCount + 1);
    } catch (err) {
      console.log(err);
      showError(err);
    }
  };

  // Find which status comes next
  let nextStatus = "";
  if (selectedOrder !== null) {
    if (selectedOrder.status === "PENDING") {
      nextStatus = "CONFIRMED";
    } else if (selectedOrder.status === "CONFIRMED") {
      nextStatus = "SHIPPED";
    } else if (selectedOrder.status === "SHIPPED") {
      nextStatus = "DELIVERED";
    }
  }

  return (
    <div>
      <Navbar />
      <div className="page">
        <h2>All Orders</h2>

        {error && <div className="error">{error}</div>}
        {success && <div className="success">{success}</div>}

        <div className="toolbar">
          <label>Status: </label>
          <select value={statusFilter} onChange={handleFilterChange}>
            <option value="">All</option>
            <option value="PENDING">PENDING</option>
            <option value="CONFIRMED">CONFIRMED</option>
            <option value="SHIPPED">SHIPPED</option>
            <option value="DELIVERED">DELIVERED</option>
          </select>
        </div>

        {loading && <p>Loading...</p>}
        {!loading && orders.length === 0 && <p>No orders found.</p>}

        {orders.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Order</th>
                <th>Distributor</th>
                <th>Date</th>
                <th>Total</th>
                <th>Status</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {orders.map((order) => (
                <tr key={order.id}>
                  <td>#{order.id}</td>
                  <td>{order.distributorName}</td>
                  <td>{new Date(order.createdAt).toLocaleString()}</td>
                  <td>₹{order.totalAmount}</td>
                  <td>
                    <span className={"badge " + order.status}>{order.status}</span>
                  </td>
                  <td>
                    <button
                      className="view-btn"
                      onClick={() => viewOrder(order.id)}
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
            <h3>Order #{selectedOrder.id}</h3>
            <p>
              Distributor: <b>{selectedOrder.distributorName}</b>
            </p>
            <p>
              Status:{" "}
              <span className={"badge " + selectedOrder.status}>
                {selectedOrder.status}
              </span>
            </p>

            <table className="table">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Qty</th>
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
              Total: <b>₹{selectedOrder.totalAmount}</b>
            </p>

            {nextStatus !== "" && (
              <button
                className="primary-btn"
                onClick={() => changeStatus(nextStatus)}
              >
                Mark as {nextStatus}
              </button>
            )}
            {nextStatus === "" && <p>This order is completed.</p>}

            <button
              className="secondary-btn"
              onClick={() => setSelectedOrder(null)}
            >
              Close
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export default AdminOrdersPage;