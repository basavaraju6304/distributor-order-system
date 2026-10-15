import { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import Navbar from "../components/Navbar";

function PlaceOrderPage() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [placing, setPlacing] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  // Load all products once, when the page opens
  useEffect(() => {
    const loadProducts = async () => {
      try {
        const res = await axiosClient.get("/products", {
          params: { size: 50 },
        });

        const rows = [];
        for (const p of res.data.content) {
          rows.push({
            id: p.id,
            name: p.name,
            description: p.description,
            price: p.price,
            quantity: 0,
          });
        }
        setProducts(rows);
      } catch (err) {
        console.log(err);
        setError("Could not load products. Please try again.");
      }
      setLoading(false);
    };

    loadProducts();
  }, []);

  // Called when the user types a quantity for one product
  const changeQuantity = (productId, text) => {
    let number = parseInt(text);
    if (isNaN(number) || number < 0) {
      number = 0;
    }

    const rows = [];
    for (const p of products) {
      if (p.id === productId) {
        rows.push({
          id: p.id,
          name: p.name,
          description: p.description,
          price: p.price,
          quantity: number,
        });
      } else {
        rows.push(p);
      }
    }
    setProducts(rows);
  };

  // Called when the user clicks Place Order
  const handlePlaceOrder = async () => {
    setError("");
    setSuccess("");

    const items = [];
    for (const p of products) {
      if (p.quantity > 0) {
        items.push({ productId: p.id, quantity: p.quantity });
      }
    }

    if (items.length === 0) {
      setError("Please enter a quantity for at least one product.");
      return;
    }

    setPlacing(true);
    try {
      const res = await axiosClient.post("/orders", { items: items });
      setSuccess(
        "Order placed successfully. Order number: " +
          res.data.id +
          ", Total: ₹" +
          res.data.totalAmount
      );

      const cleared = [];
      for (const p of products) {
        cleared.push({
          id: p.id,
          name: p.name,
          description: p.description,
          price: p.price,
          quantity: 0,
        });
      }
      setProducts(cleared);
    } catch (err) {
      if (err.response) {
        setError(err.response.data.message || "Could not place order.");
      } else {
        setError("Cannot reach the server. Is the backend running?");
      }
    }
    setPlacing(false);
  };

  // Grand total, calculated while drawing the page
  let grandTotal = 0;
  for (const p of products) {
    grandTotal = grandTotal + p.price * p.quantity;
  }

  let buttonText = "Place Order";
  if (placing) {
    buttonText = "Placing order...";
  }

  return (
    <div>
      <Navbar />
      <div className="page">
        <h2>Place Order</h2>

        {error && <div className="error">{error}</div>}
        {success && <div className="success">{success}</div>}
        {loading && <p>Loading...</p>}

        {products.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Price</th>
                <th>Quantity</th>
                <th>Line total</th>
              </tr>
            </thead>
            <tbody>
              {products.map((product) => (
                <tr key={product.id}>
                  <td>{product.name}</td>
                  <td>₹{product.price}</td>
                  <td>
                    <input
                      className="qty-input"
                      type="number"
                      min="0"
                      value={product.quantity}
                      onChange={(e) =>
                        changeQuantity(product.id, e.target.value)
                      }
                    />
                  </td>
                  <td>₹{(product.price * product.quantity).toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {products.length > 0 && (
          <div className="total-box">
            <b>Grand total: ₹{grandTotal.toFixed(2)}</b>
            <div>
              <button
                className="primary-btn"
                onClick={handlePlaceOrder}
                disabled={placing}
              >
                {buttonText}
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

export default PlaceOrderPage;