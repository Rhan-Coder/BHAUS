import React, { useState } from "react";
import { createRoot } from "react-dom/client";
import Login from "./Login";
import Header from "./Header";
import MainContent from "./MainContent";
import "./styles.css";

function App() {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem("bhaus_user")); } catch { return null; }
  });

  const login = (token, u) => {
    localStorage.setItem("bhaus_token", token);
    localStorage.setItem("bhaus_user", JSON.stringify(u));
    setUser(u);
  };
  const logout = () => { localStorage.clear(); setUser(null); };

  if (!user) return <Login onLogin={login} />;
  return (
    <div className="app">
      <Header user={user} onLogout={logout} />
      <MainContent user={user} />
    </div>
  );
}

createRoot(document.getElementById("root")).render(<App />);
