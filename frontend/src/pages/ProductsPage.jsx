import { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import Navbar from "../components/Navbar";

function ProductsPage() {
  const [products, setProducts] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [searchText, setSearchText] = useState("");
  const [appliedSearch, setAppliedSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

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
        setError("");
      } catch (err) {
        console.log(err);
        setError("Could not load products. Please try again.");
      }
      setLoading(false);
    };

    loadProducts();
  }, [page, appliedSearch]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    setAppliedSearch(searchText);
  };

  const handleClear = () => {
    setSearchText("");
    setAppliedSearch("");
    setPage(0);
  };

  return (
    <div>
      <Navbar />
      <div className="page">
        <h2>Products</h2>

        <form className="toolbar" onSubmit={handleSearch}>
          <input
            placeholder="Search by name"
            value={searchText}
            onChange={(e) => setSearchText(e.target.value)}
          />
          <button type="submit">Search</button>
          {appliedSearch !== "" && (
            <button type="button" onClick={handleClear}>
              Clear
            </button>
          )}
        </form>

        {error && <div className="error">{error}</div>}
        {loading && <p>Loading...</p>}
        {!loading && products.length === 0 && <p>No products found.</p>}

        {products.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Description</th>
                <th>Price</th>
              </tr>
            </thead>
            <tbody>
              {products.map((product) => (
                <tr key={product.id}>
                  <td>{product.name}</td>
                  <td>{product.description}</td>
                  <td>₹{product.price}</td>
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

export default ProductsPage;