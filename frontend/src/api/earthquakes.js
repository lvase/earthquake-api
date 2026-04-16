const BASE_URL = "/api/earthquakes";

function buildQuery(params) {
  const query = new URLSearchParams();
  if (params.after) {
    query.set("after", params.after);
  }
  if (params.minMagnitude) {
    query.set("minMagnitude", params.minMagnitude);
  }
  const raw = query.toString();
  return raw ? `?${raw}` : "";
}

async function parseError(response) {
  try {
    const data = await response.json();
    return data.message || response.statusText;
  } catch {
    return response.statusText;
  }
}

export async function getEarthquakes({ after, minMagnitude }) {
  const response = await fetch(`${BASE_URL}${buildQuery({ after, minMagnitude })}`);
  if (!response.ok) {
    throw new Error(await parseError(response));
  }
  return response.json();
}

export async function syncEarthquakes({ after }) {
  const response = await fetch(`${BASE_URL}/sync${buildQuery({ after })}`, {
    method: "POST"
  });

  if (!response.ok) {
    throw new Error(await parseError(response));
  }

  return response.json();
}

export async function deleteEarthquake(id) {
  const response = await fetch(`${BASE_URL}/${id}`, {
    method: "DELETE"
  });

  if (!response.ok) {
    throw new Error(await parseError(response));
  }
}

