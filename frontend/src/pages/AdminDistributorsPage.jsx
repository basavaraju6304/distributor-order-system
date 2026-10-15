import { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import Navbar from "../components/Navbar";

function AdminDistributorsPage() {
  // Table data
  const [distributors, setDistributors] = useState([]);
  const [reloadCount, setReloadCount] = useState(0);
  const [loading, setLoading] = useState(true);

  // Messages
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  // Form data. editingId is null in Add mode, and the distributor id in Edit mode
  const [editingId, setEditingId] = useState(null);
  const [name, setName] = useState("");
  const [city, setCity] = useState("");
  const [phone, setPhone] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  // Load the table when the page opens, or when reloadCount changes
  useEffect(() => {
    const loadDistributors = async () => {
      try {
        const res = await axiosClient.get("/distributors");
        setDistributors(res.data);
      } catch (err) {
        console.log(err);
        setError("Could not load distributors. Please try again.");
      }
      setLoading(false);
    };

    loadDistributors();
  }, [reloadCount]);

  const clearForm = () => {
    setEditingId(null);
    setName("");
    setCity("");
    setPhone("");
    setUsername("");
    setPassword("");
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

    try {
      if (editingId === null) {
        const body = {
          name: name,
          city: city,
          phone: phone,
          username: username,
          password: password,
        };
        await axiosClient.post("/distributors", body);
        setSuccess("Distributor created.");
      } else {
        const body = {
          name: name,
          city: city,
          phone: phone,
        };
        await axiosClient.put("/distributors/" + editingId, body);
        setSuccess("Distributor updated.");
      }
      clearForm();
      setReloadCount(reloadCount + 1);
    } catch (err) {
      console.log(err);
      showError(err);
    }
  };

  // Click on Edit: put the distributor's values into the form
  const handleEdit = (distributor) => {
    setError("");
    setSuccess("");
    setEditingId(distributor.id);
    setName(distributor.name);
    setCity(distributor.city || "");
    setPhone(distributor.phone || "");
  };

  // Click on Delete
  const handleDelete = async (distributor) => {
    const sure = window.confirm("Delete distributor " + distributor.name + "?");
    if (!sure) {
      return;
    }

    setError("");
    setSuccess("");
    try {
      await axiosClient.delete("/distributors/" + distributor.id);
      setSuccess("Distributor deleted.");
      setReloadCount(reloadCount + 1);
    } catch (err) {
      console.log(err);
      showError(err);
    }
  };

  let formTitle = "Add new distributor";
  let submitText = "Create distributor";
  if (editingId !== null) {
    formTitle = "Edit distributor";
    submitText = "Update distributor";
  }

  return (
    <div>
      <Navbar />
      <div className="page">
        <h2>Manage Distributors</h2>

        {error && <div className="error">{error}</div>}
        {success && <div className="success">{success}</div>}

        <form className="form-card" onSubmit={handleSubmit} autoComplete="off">
          <h3>{formTitle}</h3>
          <div className="form-row">
            <input
              placeholder="Name"
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
            <input
              placeholder="City"
              value={city}
              onChange={(e) => setCity(e.target.value)}
            />
            <input
              placeholder="Phone (10 digits)"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
            />
          </div>

          {editingId === null && (
            <div className="form-row">
              <input
                placeholder="Login username"
                autoComplete="off"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
              <input
                placeholder="Login password"
                type="password"
                autoComplete="new-password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>
          )}

          <button className="primary-btn" type="submit">
            {submitText}
          </button>
          {editingId !== null && (
            <button className="secondary-btn" type="button" onClick={clearForm}>
              Cancel
            </button>
          )}
        </form>

        {loading && <p>Loading...</p>}
        {!loading && distributors.length === 0 && <p>No distributors found.</p>}

        {distributors.length > 0 && (
          <table className="table">
            <thead>
              <tr>
                <th>Name</th>
                <th>City</th>
                <th>Phone</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {distributors.map((distributor) => (
                <tr key={distributor.id}>
                  <td>{distributor.name}</td>
                  <td>{distributor.city}</td>
                  <td>{distributor.phone}</td>
                  <td className="actions">
                    <button
                      className="view-btn"
                      onClick={() => handleEdit(distributor)}
                    >
                      Edit
                    </button>
                    <button
                      className="danger-btn"
                      onClick={() => handleDelete(distributor)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

export default AdminDistributorsPage;