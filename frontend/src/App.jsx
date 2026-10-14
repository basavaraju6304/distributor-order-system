import { useEffect, useState } from "react";
import axios from "axios";

function App() {
  const [message, setMessage] = useState("Loading...");

  useEffect(() => {
    axios
      .get("http://localhost:8080/api/healthTest")
      .then((res) => setMessage(String(res.data)))
      .catch((err) => setMessage("Failed: " + err.message));
  }, []);

  return (
    <div style={{ padding: 24 }}>
      <h1>Order Management</h1>
      <p>Backend says: {message}</p>
    </div>
  );
}

export default App;