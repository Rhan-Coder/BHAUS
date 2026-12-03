import { useState, useEffect, useCallback } from "react";
import { api } from "./api";

// type: "maintenance" | "visitor" | "payments"
export default function useRequests(type) {
  const [items, setItems] = useState([]);
  const [error, setError] = useState("");

  const load = useCallback(
    () => api("/" + type).then(setItems).catch((e) => setError(e.message)),
    [type]
  );
  useEffect(() => { load(); }, [load]);

  const add = async (body) => { await api("/" + type, "POST", body); await load(); };
  const act = async (path, body, method = "PATCH") => { await api(`/${type}/${path}`, method, body); await load(); };

  return { items, error, add, act };
}
