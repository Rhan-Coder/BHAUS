export default function Header({ user, onLogout }) {
  return (
    <header className="header">
      <div className="logo">B</div>
      <div>
        <h1>BHAUS</h1>
        <p>Boarding House Administration User System</p>
      </div>
      <div className="who">
        <span>{user.full_name}</span>
        <span className="role-tag">{user.role === "admin" ? "Admin" : "Tenant"}</span>
        <button className="btn" onClick={onLogout}>Log out</button>
      </div>
    </header>
  );
}
