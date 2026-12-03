export default function Maintenancebtn({ active, onClick, hasUnreadUpdate }) {
  return (
    <button
      className={"nav-btn " + (active ? "active" : "")}
      onClick={onClick}
      aria-label={hasUnreadUpdate ? "Maintenance, unread request update" : undefined}
      title={hasUnreadUpdate ? "Unread request update" : undefined}
    >
      <span>🛠️</span> Maintenance
      {hasUnreadUpdate && <span className="nav-indicator" aria-hidden="true" />}
    </button>
  );
}
