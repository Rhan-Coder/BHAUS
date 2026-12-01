export default function Homebtn({ view, active, onClick }) {
  const admin = view === "admin";
  return (
    <button className={"nav-btn " + (active ? "active" : "")} onClick={onClick}>
      <span>{admin ? "📊" : "🏠"}</span> {admin ? "Overview" : "Home"}
    </button>
  );
}
