import { useEffect, useState } from "react";
import {
  deleteEarthquake,
  getEarthquakes,
  syncEarthquakes
} from "./api/earthquakes";

function formatInstant(value) {
  if (!value) {
    return "-";
  }

  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString();
}

export default function App() {
  const [earthquakes, setEarthquakes] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [filterAfter, setFilterAfter] = useState("");
  const [filterMinMagnitude, setFilterMinMagnitude] = useState("");

  const [syncAfter, setSyncAfter] = useState("");
  const [syncResult, setSyncResult] = useState(null);

  async function loadEarthquakes() {
    try {
      setLoading(true);
      setError("");
      const data = await getEarthquakes({
        after: filterAfter || undefined,
        minMagnitude: filterMinMagnitude || undefined
      });
      setEarthquakes(data);
    } catch (loadError) {
      setError(loadError.message || "Failed to load earthquakes");
    } finally {
      setLoading(false);
    }
  }

  async function handleSync(event) {
    event.preventDefault();

    try {
      setLoading(true);
      setError("");
      const result = await syncEarthquakes({ after: syncAfter || undefined });
      setSyncResult(result);
      await loadEarthquakes();
    } catch (syncError) {
      setError(syncError.message || "Failed to sync earthquakes");
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(id) {
    try {
      setLoading(true);
      setError("");
      await deleteEarthquake(id);
      await loadEarthquakes();
    } catch (deleteError) {
      setError(deleteError.message || "Failed to delete earthquake");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadEarthquakes();
  }, []);

  return (
    <div className="container">
      <header>
        <h1>Earthquake Dashboard</h1>
        <p>USGS recent earthquakes stored in the API database.</p>
      </header>

      <section className="panel">
        <h2>Sync</h2>
        <form className="inline-form" onSubmit={handleSync}>
          <label htmlFor="syncAfter">After (ISO-8601)</label>
          <input
            id="syncAfter"
            type="text"
            placeholder="2026-01-01T00:00:00Z"
            value={syncAfter}
            onChange={(event) => setSyncAfter(event.target.value)}
          />
          <button type="submit" disabled={loading}>
            Sync Data
          </button>
        </form>
        {syncResult && (
          <p className="status">
            Synced: fetched {syncResult.fetchedCount}, stored {syncResult.storedCount},
            filtered out {syncResult.filteredOutCount}
          </p>
        )}
      </section>

      <section className="panel">
        <h2>Filters</h2>
        <form
          className="inline-form"
          onSubmit={(event) => {
            event.preventDefault();
            loadEarthquakes();
          }}
        >
          <label htmlFor="filterAfter">After (ISO-8601)</label>
          <input
            id="filterAfter"
            type="text"
            placeholder="2026-01-01T00:00:00Z"
            value={filterAfter}
            onChange={(event) => setFilterAfter(event.target.value)}
          />

          <label htmlFor="filterMinMagnitude">Min Magnitude</label>
          <input
            id="filterMinMagnitude"
            type="number"
            step="0.1"
            placeholder="2.0"
            value={filterMinMagnitude}
            onChange={(event) => setFilterMinMagnitude(event.target.value)}
          />

          <button type="submit" disabled={loading}>
            Apply Filters
          </button>
        </form>
      </section>

      {error && <p className="error">{error}</p>}

      <section className="panel">
        <h2>Stored Earthquakes ({earthquakes.length})</h2>
        {loading && <p>Loading...</p>}
        {!loading && earthquakes.length === 0 && <p>No earthquakes found.</p>}

        {!loading && earthquakes.length > 0 && (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Magnitude</th>
                  <th>Mag Type</th>
                  <th>Place</th>
                  <th>Title</th>
                  <th>Time</th>
                  <th>Coordinates</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {earthquakes.map((earthquake) => (
                  <tr key={earthquake.id}>
                    <td>{earthquake.id}</td>
                    <td>{earthquake.magnitude}</td>
                    <td>{earthquake.magType || "-"}</td>
                    <td>{earthquake.place || "-"}</td>
                    <td>{earthquake.title || "-"}</td>
                    <td>{formatInstant(earthquake.eventTime)}</td>
                    <td>
                      {earthquake.latitude != null && earthquake.longitude != null
                        ? `${earthquake.latitude}, ${earthquake.longitude}`
                        : "-"}
                    </td>
                    <td>
                      <button
                        type="button"
                        className="danger"
                        onClick={() => handleDelete(earthquake.id)}
                        disabled={loading}
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}

