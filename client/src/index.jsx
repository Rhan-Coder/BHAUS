import React, { useLayoutEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import Login from "./Login";
import Header from "./Header";
import MainContent from "./MainContent";
import "./styles.css";

const THEME_STORAGE_KEY = "bhaus.theme";

function readSavedTheme() {
  try {
    const savedTheme = localStorage.getItem(THEME_STORAGE_KEY);
    if (savedTheme === "light" || savedTheme === "dark") return savedTheme;
  } catch (error) {
    console.error("Unable to read the saved theme.", error);
  }
  return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches
    ? "dark"
    : "light";
}

function App() {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem("bhaus_user")); } catch { return null; }
  });
  const [theme, setTheme] = useState(readSavedTheme);

  useLayoutEffect(() => {
    document.documentElement.dataset.theme = theme;
    try {
      localStorage.setItem(THEME_STORAGE_KEY, theme);
    } catch (error) {
      console.error("Unable to save the theme preference.", error);
    }
  }, [theme]);

  const login = (token, u) => {
    localStorage.setItem("bhaus_token", token);
    localStorage.setItem("bhaus_user", JSON.stringify(u));
    setUser(u);
  };
  const logout = () => {
    localStorage.removeItem("bhaus_token");
    localStorage.removeItem("bhaus_user");
    setUser(null);
  };
  const toggleTheme = () => setTheme((current) => current === "dark" ? "light" : "dark");

  if (!user) return <Login onLogin={login} theme={theme} onToggleTheme={toggleTheme} />;
  return (
    <div className="app">
      <Header user={user} onLogout={logout} theme={theme} onToggleTheme={toggleTheme} />
      <MainContent user={user} />
    </div>
  );
}

createRoot(document.getElementById("root")).render(<App />);
