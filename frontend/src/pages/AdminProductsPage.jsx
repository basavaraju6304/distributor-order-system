import { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import Navbar from "../components/Navbar";

function AdminProductsPage() {
  // Table data
  const [products, setProducts] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [searchText, setSearchText] = useState("");
  const [appliedSearch, setAppliedSearch] = useState("");
  const [reloadCount, setReloadCount] = useState(0);
  const [loading, setLoading] = useState(true);

  // Messages
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  // Form data. editingId is null in Add mode, and the product id in Edit mode
  const [editingId, setEditingId] = useState(null);
  const [name, setName] = useState("");
  const [price, setPrice] = useState("");
  const [description, setDescription] = useState("");

  // Load the table when the page opens, or when page/search/reloadCount changes
  useEffect(() => {
    const loadProducts = async () => {
      const params = { page: page, size: 5 };
      if (appliedSearch !== "") {
        params.search = appliedSearch;
      }

      try {
        const res = await axiosClient.get("/products", { params: params });
        setProducts(res.data.content);
        setTotalPages(res.data.totalPages);
      } catch (err) {
        console.log(err);
        setError("Could not load products. Please try again.");
      }
      setLoading(false);
    };

    loadProducts();
  }, [page, appliedSearch, reloadCount]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    setAppliedSearch(searchText);
  };

  const handleClearSearch = () => {
    setSearchText("");
    setAppliedSearch("");
    setPage(0);
  };

  const clearForm = () => {
    setEditingId(null);
    setName("");
    setPrice("");
    setDescription("");
  };

  // Shows the backend's error message in the red box
  const showError = (err) => {
    if (err.response) {
      let message = err.response.data.message || "Something went wrong";
      const fieldErrors = err.response.data.errors;
      if (fieldErrors) {
        message = message + ": " + Object.values(fieldErrors).join(", ");
      }
      setError(message);
    } else {
      setError("Cannot reach the server. Is the backend running?");
    }
  };

  // Add or Update, depending on editingId
  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setSuccess("");

    const body = {
      name: name,
      price: parseFloat(price),
      description: description,
    };

    try {
      if (editingId === null) {
        await axiosClient.post("/products", body);
        setSuccess("Product added.");
      } else {
        await axiosClient.put("/products/" + editingId, body);
        setSuccess("Product updated.");
      }
      clearForm();
      setReloadCount(reloadCount + 1);
    } catch (err) {
      console.log(err);
      showError(err);
    }
  };

  // Click on Edit: put the product's values into the form
  const handleEdit = (product) => {
    setError("");
    setSuccess("");
    setEditingId(product.id);
    setName(product.name);
    setPrice(String(product.price));
    setDescription(product.description || "");
  };

  // Click on Delete
  const handleDelete = async (product) => {
    const sure = window.confirm("Delete product " + product.name + "?");
    if (!sure) {
      return;
    }

    setError("");
    setSuccess("");
    try {
      await axiosClient.delete("/products/" + product.id);
      setSuccess("Product deleted.");
      if (products.length === 1 && page > 0) {
        setPage(page - 1);
      }
      setReloadCount(reloadCount + 1);
    } catch (err) {
      console.log(err);
      showError(err);
    }
  };

  let formTitle = "Add new product";
  let submitText = "Add product";
  if (editingId !== null) {
    formTitle = "Edit product";
    submitText = "Update product";
  }

  return (
    <div>
      <Navbar />
      <div className="page">
        <h2>Manage Products</h2>

        {error && <div className="error">{error}</div>}
        {success && <div className="success">{success}</div>}

        <form className="form-card" onSubmit={handleSubmit}>
          <h3>{formTitle}</h3>
          <div className="form-row">
            <input
              placeholder="Name"
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
            <input
              placeholder="Price"
              type="number"
              step="0.01"
              value={price}
              onChange={(e) => setPrice(e.target.value)}
            />
            <input
              placeholder="Description"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>
          <button className="primary-btn" type="submit">
            {submitText}
          </button>
          {editingId !== null && (
            <button className="secondary-btn" type="button" onClick={clearForm}>
              Cancel
            </button>
          )}
        </form>

        <form className="toolbar" onSubmit={handleSearch}>
          <input
            placeholder="Search by name"
            value={searchText}
            onChange={(e) => setSearchText(e.target.value)}
          />
          <button type="submit">Search</button>
          {appliedSearch !== "" && (
            <button type="button" onClick={handleClearSearch}>
              Clear
            </button>
          )}
        </form>

        {loading && <p>Loading...</p>}
        {!loading && products.length === 0 && <p>No products found.</p>}

        {products.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Description</th>
                <th>Price</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {products.map((product) => (
                <tr key={product.id}>
                  <td>{product.name}</td>
                  <td>{product.description}</td>
                  <td>₹{product.price}</td>
                  <td className="actions">
                    <button
                      className="view-btn"
                      onClick={() => handleEdit(product)}
                    >
                      Edit
                    </button>
                    <button
                      className="danger-btn"
                      onClick={() => handleDelete(product)}
                    >
                      Delete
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
      </div>
    </div>
  );
}

export default AdminProductsPage;