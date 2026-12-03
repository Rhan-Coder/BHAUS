import ThemeToggle from "./ThemeToggle";

export default function Header({ user, onLogout, theme, onToggleTheme }) {
  return (
    <header className="header">
      <div className="brand">
        <div className="logo">B</div>
        <div>
          <h1>BHAUS</h1>
          <p>Boarding House Administration User System</p>
        </div>
      </div>
      <div className="who">
        <div className="who-copy">
          <span>{user.full_name}</span>
          <span className="role-tag">{user.role === "admin" ? "Admin" : "Tenant"}</span>
        </div>
        <ThemeToggle theme={theme} onToggle={onToggleTheme} />
        <button className="btn btn-quiet" onClick={onLogout}>Log out</button>
      </div>
    </header>
  );
}
